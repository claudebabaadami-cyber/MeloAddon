extends Node3D

var player: CharacterBody3D
var camera: Camera3D
var yaw := 0.0
var pitch := -0.18
var move_vec := Vector2.ZERO
var speed := 7.0
var touch_look_id := -1

func _ready() -> void:
    _make_city()
    _make_player()
    _make_mobile_ui()

func _make_city() -> void:
    _box(Vector3(0, -0.25, 0), Vector3(240, 0.5, 240), Color(0.23, 0.42, 0.25))
    for x in range(-5, 6):
        for z in range(-5, 6):
            var px := x * 20.0
            var pz := z * 20.0
            _box(Vector3(px, 0.02, pz), Vector3(5.5, 0.08, 20), Color(0.12, 0.13, 0.15))
            _box(Vector3(px, 0.02, pz), Vector3(20, 0.08, 5.5), Color(0.12, 0.13, 0.15))
            if x != 0 or z != 0:
                var h := float(5 + ((x * 13 + z * 7) % 16 + 16) % 16)
                var tint := Color(0.62, 0.57, 0.48) if (x + z) % 2 == 0 else Color(0.48, 0.53, 0.59)
                _box(Vector3(px + 7.2, h / 2.0, pz + 7.2), Vector3(7.5, h, 7.5), tint)
                _box(Vector3(px - 7.2, h / 2.0, pz - 7.2), Vector3(7.5, h, 7.5), tint.darkened(0.12))
    _box(Vector3(0, 12, -38), Vector3(9, 24, 9), Color(0.72, 0.62, 0.42))
    _box(Vector3(0, 25, -38), Vector3(3, 5, 3), Color(0.8, 0.72, 0.56))
    _box(Vector3(0, -0.1, -105), Vector3(240, 0.3, 25), Color(0.12, 0.35, 0.58))

func _box(pos: Vector3, size: Vector3, color: Color) -> MeshInstance3D:
    var m := MeshInstance3D.new()
    var mesh := BoxMesh.new()
    mesh.size = size
    m.mesh = mesh
    var mat := StandardMaterial3D.new()
    mat.albedo_color = color
    m.material_override = mat
    m.position = pos
    add_child(m)
    return m

func _make_player() -> void:
    player = CharacterBody3D.new()
    player.position = Vector3(0, 1.1, 0)
    var collider := CollisionShape3D.new()
    var shape := CapsuleShape3D.new()
    shape.radius = 0.42
    shape.height = 1.8
    collider.shape = shape
    player.add_child(collider)
    var body := MeshInstance3D.new()
    var capsule := CapsuleMesh.new()
    capsule.radius = 0.42
    capsule.height = 1.8
    body.mesh = capsule
    var mat := StandardMaterial3D.new()
    mat.albedo_color = Color(0.18, 0.32, 0.78)
    body.material_override = mat
    player.add_child(body)
    add_child(player)
    camera = Camera3D.new()
    camera.position = Vector3(0, 2.2, 5.5)
    camera.current = true
    player.add_child(camera)
    _update_camera()

func _update_camera() -> void:
    camera.rotation = Vector3(pitch, yaw, 0)
    camera.position = Vector3(0, 2.2, 5.5)

func _physics_process(delta: float) -> void:
    var direction := -player.global_transform.basis.z * move_vec.y + player.global_transform.basis.x * move_vec.x
    if direction.length() > 0.01:
        direction = direction.normalized()
    player.velocity.x = direction.x * speed
    player.velocity.z = direction.z * speed
    player.velocity.y -= 20.0 * delta
    if player.is_on_floor() and player.velocity.y < 0:
        player.velocity.y = -0.5
    player.move_and_slide()

func _input(event: InputEvent) -> void:
    if event is InputEventScreenTouch:
        if event.pressed and event.position.x > get_viewport().size.x * 0.42:
            touch_look_id = event.index
        elif not event.pressed and event.index == touch_look_id:
            touch_look_id = -1
    elif event is InputEventScreenDrag and event.index == touch_look_id:
        yaw -= event.relative.x * 0.004
        pitch = clamp(pitch - event.relative.y * 0.003, -0.8, 0.35)
        _update_camera()
    elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_RIGHT):
        yaw -= event.relative.x * 0.004
        pitch = clamp(pitch - event.relative.y * 0.003, -0.8, 0.35)
        _update_camera()

func _make_mobile_ui() -> void:
    var layer := CanvasLayer.new()
    add_child(layer)
    _make_button(layer, "◀", Vector2(28, 510), Vector2(90, 90), Vector2(-1, 0))
    _make_button(layer, "▶", Vector2(208, 510), Vector2(90, 90), Vector2(1, 0))
    _make_button(layer, "▲", Vector2(118, 420), Vector2(90, 90), Vector2(0, 1))
    _make_button(layer, "▼", Vector2(118, 600), Vector2(90, 90), Vector2(0, -1))
    var hint := Label.new()
    hint.text = "İSTANBUL OPEN CITY  •  Sağ taraf: kamerayı çevir"
    hint.position = Vector2(20, 20)
    hint.add_theme_font_size_override("font_size", 24)
    layer.add_child(hint)

func _make_button(layer: CanvasLayer, caption: String, pos: Vector2, dimensions: Vector2, axis: Vector2) -> void:
    var button := Button.new()
    button.text = caption
    button.position = pos
    button.size = dimensions
    layer.add_child(button)
    button.button_down.connect(func(): move_vec = axis)
    button.button_up.connect(func(): move_vec = Vector2.ZERO)

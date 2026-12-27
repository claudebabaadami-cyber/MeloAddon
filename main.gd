extends Node3D

# Yenikent mobile city prototype: movement, shops, NPC dialogue, needs and a drivable demo car.
var player: CharacterBody3D
var player_body_material: StandardMaterial3D
var player_visual: MeshInstance3D
var hair_visual: MeshInstance3D
var hair_material: StandardMaterial3D
var hair_style_index := 0
var emote_timer := 0.0
var emote_kind := 0
var outfit_index := 0
var camera: Camera3D
var vehicle: CharacterBody3D
var vehicle_body_mesh: MeshInstance3D
var vehicle_cabin_mesh: MeshInstance3D
var vehicle_collision_shape: CollisionShape3D
var vehicle_model_id := "sedan"
var vehicle_condition := 100.0
var driving := false
var yaw := 0.0
var pitch := -0.22
var move_vec := Vector2.ZERO
var held_moves: Dictionary = {}
var player_speed := 5.5
var vehicle_speed := 0.0
var cash := 1200
var hunger := 100.0
var energy := 100.0
var thirst := 100.0
var world_time := 9.0
var status_label: Label
var prompt_label: Label
var hud_label: Label
var minimap
var interactables: Array[Dictionary] = []
var touch_look_id := -1
var stats_clock := 0.0
var running := false
var mission_active := false
var mission_target := Vector3(48, 0, 24)
var mission_marker: MeshInstance3D
var mission_board_position := Vector3(-2, 0, 5)
var mission_reward := 450
var npc_agents: Array[Dictionary] = []
var weather_rain := false
var sun_light: DirectionalLight3D
var world_environment: WorldEnvironment
var rain_particles: GPUParticles3D
var day_clock := 0.0
var graphics_profile := 2
var lod_clock := 0.0
var feature_system
var ui_base_layout:Dictionary={}

func _ready() -> void:
    _make_environment()
    _make_city()
    _make_player()
    _make_vehicle()
    _make_npcs()
    _make_mission_board()
    _make_mobile_ui()
    get_viewport().size_changed.connect(_layout_mobile_ui)
    _layout_mobile_ui()
    feature_system = load("res://gameplay_systems.gd").new()
    add_child(feature_system)
    feature_system.setup(self)
    _load_game()
    _apply_graphics_profile()
    _update_hud()

func _make_environment() -> void:
    var env := WorldEnvironment.new()
    world_environment = env
    var environment := Environment.new()
    environment.background_mode = Environment.BG_SKY
    environment.sky = Sky.new()
    environment.sky.sky_material = ProceduralSkyMaterial.new()
    environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
    environment.ambient_light_color = Color(0.72, 0.78, 0.9)
    environment.ambient_light_energy = 0.65
    environment.tonemap_mode = Environment.TONE_MAPPER_FILMIC
    env.environment = environment
    add_child(env)
    var sun := DirectionalLight3D.new()
    sun.rotation_degrees = Vector3(-48, -28, 0)
    sun.light_energy = 1.15
    sun.shadow_enabled = false
    sun_light = sun
    add_child(sun)

func _make_city() -> void:
    _solid_box(Vector3(0, -0.3, 0), Vector3(240, 0.6, 240), Color(0.28, 0.43, 0.27))
    # Road grid, with blocks of varied buildings around the streets.
    for x in range(-4, 5):
        for z in range(-4, 5):
            var px := x * 24.0
            var pz := z * 24.0
            _box(Vector3(px, 0.015, pz), Vector3(6.5, 0.05, 24), Color(0.12, 0.13, 0.15))
            _box(Vector3(px, 0.02, pz), Vector3(24, 0.05, 6.5), Color(0.12, 0.13, 0.15))
            if (x != 0 or z != 0) and abs(x) < 4 and abs(z) < 4:
                var height := 5.0 + float((abs(x * 7 + z * 11) % 4)) * 2.4
                var wall_color: Color = [Color(0.73, 0.62, 0.49), Color(0.62, 0.68, 0.72), Color(0.78, 0.73, 0.62)][abs(x + z) % 3]
                _building(Vector3(px + 8.2, height / 2.0, pz + 8.2), Vector3(8.4, height, 8.4), wall_color)
                _building(Vector3(px - 8.2, height / 2.0, pz - 8.2), Vector3(8.4, height + 2.0, 8.4), wall_color.darkened(0.08))
    # Named interactive storefronts in the starting neighborhood.
    _named_building(Vector3(10, 2.4, -2), Vector3(7, 4.8, 7), Color(0.78, 0.22, 0.18), "MAHALLE BAKKALI", "shop")
    _named_building(Vector3(-10, 2.4, -2), Vector3(7, 4.8, 7), Color(0.18, 0.52, 0.28), "YENİ MARKET", "shop")
    _named_building(Vector3(10, 2.8, 18), Vector3(7, 5.6, 7), Color(0.82, 0.62, 0.2), "DÜRÜM & KEBAP", "food")
    _named_building(Vector3(-10, 2.8, 18), Vector3(7, 5.6, 7), Color(0.3, 0.42, 0.72), "BERBER", "barber")
    _named_building(Vector3(10, 3.2, -22), Vector3(8, 6.4, 8), Color(0.72, 0.72, 0.76), "OYUNCU EVİ", "home")
    _named_building(Vector3(-10, 2.8, -22), Vector3(7, 5.6, 7), Color(0.42, 0.25, 0.58), "KIYAFETÇİ", "clothing")
    _named_building(Vector3(34, 2.6, 10), Vector3(7, 5.2, 7), Color(0.22, 0.58, 0.62), "KAFE", "food")
    _named_building(Vector3(-34, 2.6, 10), Vector3(7, 5.2, 7), Color(0.65, 0.3, 0.22), "OTO GARJ", "garage")
    _named_building(Vector3(82, 3.4, 34), Vector3(12, 6.8, 12), Color(0.78, 0.78, 0.82), "YENİKENT DEVLET HASTANESİ", "shop")
    _named_building(Vector3(82, 2.2, 10), Vector3(8, 4.4, 8), Color(0.28, 0.62, 0.42), "ECZANE", "shop")
    _named_building(Vector3(-82, 2.6, 34), Vector3(9, 5.2, 9), Color(0.18, 0.48, 0.3), "TELEFONCU", "shop")
    _named_building(Vector3(-82, 3.0, 0), Vector3(16, 6.0, 14), Color(0.38, 0.46, 0.62), "YENİKENT AVM", "shop")
    _named_building(Vector3(82, 2.8, -34), Vector3(10, 5.6, 10), Color(0.18, 0.28, 0.62), "POLİS MERKEZİ", "shop")
    _named_building(Vector3(-82, 2.8, -34), Vector3(10, 5.6, 10), Color(0.72, 0.18, 0.12), "İTFAİYE İSTASYONU", "shop")
    _named_building(Vector3(34, 2.4, -58), Vector3(8, 4.8, 8), Color(0.14, 0.48, 0.3), "MAHALLE MARKETİ", "shop")
    _named_building(Vector3(-34, 2.4, -58), Vector3(8, 4.8, 8), Color(0.16, 0.42, 0.68), "İNDİRİM MARKETİ", "shop")
    _box(Vector3(0, -0.1, -105), Vector3(240, 0.3, 25), Color(0.12, 0.35, 0.58))
    _box(Vector3(0, 0.04, -92), Vector3(240, 0.08, 3), Color(0.7, 0.68, 0.55))
    _make_street_props()

func _building(pos: Vector3, size: Vector3, color: Color) -> void:
    _solid_box(pos, size, color)
    # Roof parapet and simple facade glazing give procedural blocks more readable detail.
    _box(pos + Vector3(0, size.y / 2.0 + 0.12, 0), Vector3(size.x * 0.92, 0.24, size.z * 0.92), color.darkened(0.12))
    var window_material := StandardMaterial3D.new()
    window_material.albedo_color = Color(0.24, 0.38, 0.48, 0.92)
    window_material.roughness = 0.32
    window_material.metallic = 0.12
    var columns := clampi(int(size.x / 2.8), 1, 3)
    var rows := clampi(int(size.y / 2.1), 1, 5)
    var window_w := minf(0.78, size.x / float(columns + 1))
    var window_h := minf(0.72, size.y / float(rows + 1))
    for row in range(rows):
        var wy := pos.y - size.y * 0.5 + (float(row + 1) * size.y / float(rows + 1))
        for column in range(columns):
            var wx := pos.x - size.x * 0.5 + (float(column + 1) * size.x / float(columns + 1))
            var front_window := _box(Vector3(wx, wy, pos.z + size.z * 0.5 + 0.035), Vector3(window_w, window_h, 0.06), window_material.albedo_color)
            front_window.material_override = window_material
            var side_window := _box(Vector3(pos.x + size.x * 0.5 + 0.035, wy, pos.z - size.z * 0.5 + (float(column + 1) * size.z / float(columns + 1))), Vector3(0.06, window_h, window_w), window_material.albedo_color)
            side_window.material_override = window_material

func _named_building(pos: Vector3, size: Vector3, color: Color, title: String, kind: String) -> void:
    _building(pos, size, color)
    var sign := Label3D.new()
    sign.text = title
    sign.position = pos + Vector3(0, size.y / 2.0 + 0.7, size.z / 2.0 + 0.08)
    sign.font_size = 42
    sign.pixel_size = 0.006
    sign.modulate = Color.WHITE
    add_child(sign)
    interactables.append({"name": title, "kind": kind, "position": Vector3(pos.x, 0, pos.z)})

func _box(pos: Vector3, size: Vector3, color: Color) -> MeshInstance3D:
    var mesh_instance := MeshInstance3D.new()
    var mesh := BoxMesh.new()
    mesh.size = size
    mesh_instance.mesh = mesh
    var material := StandardMaterial3D.new()
    material.albedo_color = color
    material.roughness = 0.88
    mesh_instance.material_override = material
    mesh_instance.position = pos
    mesh_instance.visibility_range_end = 115.0
    mesh_instance.visibility_range_fade_mode = GeometryInstance3D.VISIBILITY_RANGE_FADE_DISABLED
    add_child(mesh_instance)
    return mesh_instance

func _solid_box(pos: Vector3, size: Vector3, color: Color) -> StaticBody3D:
    var body := StaticBody3D.new()
    body.position = pos
    var mesh_instance := MeshInstance3D.new()
    var mesh := BoxMesh.new()
    mesh.size = size
    mesh_instance.mesh = mesh
    var material := StandardMaterial3D.new()
    material.albedo_color = color
    material.roughness = 0.9
    mesh_instance.material_override = material
    mesh_instance.visibility_range_end = 115.0
    mesh_instance.visibility_range_fade_mode = GeometryInstance3D.VISIBILITY_RANGE_FADE_DISABLED
    body.add_child(mesh_instance)
    var collider := CollisionShape3D.new()
    var shape := BoxShape3D.new()
    shape.size = size
    collider.shape = shape
    body.add_child(collider)
    add_child(body)
    return body

func _make_player() -> void:
    player = CharacterBody3D.new()
    player.position = Vector3(0, 1.05, 5)
    var collider := CollisionShape3D.new()
    var shape := CapsuleShape3D.new()
    shape.radius = 0.38
    shape.height = 1.75
    collider.shape = shape
    player.add_child(collider)
    var body_mesh := MeshInstance3D.new()
    var capsule_mesh := CapsuleMesh.new()
    capsule_mesh.radius = 0.38
    capsule_mesh.height = 1.75
    body_mesh.mesh = capsule_mesh
    player_visual = body_mesh
    var material := StandardMaterial3D.new()
    material.albedo_color = Color(0.16, 0.34, 0.82)
    body_mesh.material_override = material
    player_body_material = material
    player.add_child(body_mesh)
    hair_visual = MeshInstance3D.new()
    var hair_mesh := SphereMesh.new()
    hair_mesh.radius = 0.25
    hair_mesh.height = 0.35
    hair_visual.mesh = hair_mesh
    hair_visual.position = Vector3(0, 0.72, 0)
    hair_material = StandardMaterial3D.new()
    hair_material.albedo_color = Color(0.18, 0.12, 0.08)
    hair_visual.material_override = hair_material
    player.add_child(hair_visual)
    _apply_hair_style()
    add_child(player)
    camera = Camera3D.new()
    camera.current = true
    add_child(camera)
    _update_camera()

func _make_vehicle() -> void:
    vehicle = CharacterBody3D.new()
    vehicle.position = Vector3(7, 0.65, 5)
    var collider := CollisionShape3D.new()
    var shape := BoxShape3D.new()
    shape.size = Vector3(2.0, 1.25, 3.8)
    collider.shape = shape
    vehicle_collision_shape=collider
    vehicle.add_child(collider)
    var car_body := MeshInstance3D.new()
    var body_mesh := BoxMesh.new()
    body_mesh.size = Vector3(2.0, 0.75, 3.8)
    car_body.mesh = body_mesh
    vehicle_body_mesh=car_body
    var body_material := StandardMaterial3D.new()
    body_material.albedo_color = Color(0.72, 0.12, 0.1)
    car_body.material_override = body_material
    car_body.position.y = 0.15
    vehicle.add_child(car_body)
    var cabin := MeshInstance3D.new()
    var cabin_mesh := BoxMesh.new()
    cabin_mesh.size = Vector3(1.55, 0.65, 1.8)
    cabin.mesh = cabin_mesh
    vehicle_cabin_mesh=cabin
    var cabin_material := StandardMaterial3D.new()
    cabin_material.albedo_color = Color(0.22, 0.32, 0.4)
    cabin.material_override = cabin_material
    cabin.position = Vector3(0, 0.78, -0.15)
    vehicle.add_child(cabin)
    add_child(vehicle)
    interactables.append({"name": "Kırmızı sedan", "kind": "vehicle", "position": Vector3(7, 0, 5)})

func _make_npcs() -> void:
    var npc_positions := [Vector3(3, 0.95, -4), Vector3(-4, 0.95, 9), Vector3(15, 0.95, 11)]
    var npc_colors := [Color(0.78, 0.5, 0.28), Color(0.3, 0.68, 0.5), Color(0.68, 0.4, 0.72)]
    var npc_names := ["Murat", "Ayşe", "Efe"]
    for i in range(npc_positions.size()):
        var npc := MeshInstance3D.new()
        var mesh := CapsuleMesh.new()
        mesh.radius = 0.34
        mesh.height = 1.7
        npc.mesh = mesh
        var material := StandardMaterial3D.new()
        material.albedo_color = npc_colors[i]
        npc.material_override = material
        npc.position = npc_positions[i]
        add_child(npc)
        interactables.append({"name": npc_names[i], "kind": "npc", "position": Vector3(npc_positions[i].x, 0, npc_positions[i].z)})
        npc_agents.append({
            "node": npc,
            "home": npc_positions[i],
            "goal": npc_positions[i],
            "timer": randf_range(1.0, 3.0),
            "direction": Vector3.ZERO,
            "panic": false,
            "panic_timer": 0.0,
            "panic_cooldown": 0.0
        })

    # Dedicated city-service NPCs: recognizable uniforms and role-based interaction.
    _make_service_npc("Polis Memuru", "polis", Vector3(-18, 0.95, 6), Color(0.12, 0.22, 0.58), Color(0.08, 0.12, 0.3))
    _make_service_npc("Doktor", "doktor", Vector3(18, 0.95, 36), Color(0.88, 0.9, 0.94), Color(0.2, 0.55, 0.78))
    _make_service_npc("İtfaiyeci", "itfaiye", Vector3(-42, 0.95, -18), Color(0.82, 0.18, 0.08), Color(0.95, 0.62, 0.12))

func _make_service_npc(display_name:String, role:String, spawn:Vector3, uniform_color:Color, accessory_color:Color) -> void:
    var person := Node3D.new()
    person.position = spawn
    person.name = role + "_npc"
    var torso := MeshInstance3D.new()
    var torso_mesh := CapsuleMesh.new()
    torso_mesh.radius = 0.34
    torso_mesh.height = 1.7
    torso.mesh = torso_mesh
    var torso_material := StandardMaterial3D.new()
    torso_material.albedo_color = uniform_color
    torso.material_override = torso_material
    person.add_child(torso)
    var headgear := MeshInstance3D.new()
    var head_mesh := CylinderMesh.new()
    head_mesh.top_radius = 0.28
    head_mesh.bottom_radius = 0.32
    head_mesh.height = 0.18
    headgear.mesh = head_mesh
    var head_material := StandardMaterial3D.new()
    head_material.albedo_color = accessory_color
    headgear.material_override = head_material
    headgear.position = Vector3(0, 0.88, 0)
    person.add_child(headgear)
    if role == "doktor":
        var badge := MeshInstance3D.new()
        var badge_mesh := BoxMesh.new()
        badge_mesh.size = Vector3(0.22, 0.28, 0.06)
        badge.mesh = badge_mesh
        var badge_material := StandardMaterial3D.new()
        badge_material.albedo_color = accessory_color
        badge.material_override = badge_material
        badge.position = Vector3(0.2, 0.18, -0.31)
        person.add_child(badge)
    add_child(person)
    interactables.append({"name": display_name, "kind": "npc_service", "role": role, "position": Vector3(spawn.x, 0, spawn.z)})

func _update_camera() -> void:
    if not is_instance_valid(camera):
        return
    var target := vehicle.global_position if driving else player.global_position
    var camera_offset := Vector3(sin(yaw) * 5.8, 2.7, cos(yaw) * 5.8)
    camera.global_position = target + camera_offset
    camera.look_at(target + Vector3(0, 1.1, 0), Vector3.UP)
    camera.rotation.x += pitch

func _physics_process(delta: float) -> void:
    world_time = fmod(world_time + delta * 0.025, 24.0)
    stats_clock += delta
    if stats_clock >= 12.0:
        stats_clock = 0.0
        hunger = maxf(0.0, hunger - 1.0)
        thirst = maxf(0.0, thirst - 1.3)
        energy = maxf(0.0, energy - 0.5)
    if driving:
        _drive_vehicle(delta)
    else:
        _move_player(delta)
    _update_camera()
    _animate_player(delta)
    if is_instance_valid(minimap):
        minimap.set_player_world_position(vehicle.global_position if driving else player.global_position)
        var nav_target:Vector3=mission_target
        var nav_active:bool=mission_active
        if is_instance_valid(feature_system) and not String(feature_system.active_job).is_empty():
            nav_target=feature_system.job_target
            nav_active=true
        minimap.set_navigation_target(nav_target,nav_active)
    if is_instance_valid(rain_particles):rain_particles.global_position=player.global_position+Vector3(0,7,0)
    day_clock+=delta
    if day_clock>=1.0:
        day_clock=0.0
        _update_day_night()
    _tick_npc_agents(delta)
    if is_instance_valid(feature_system):
        feature_system.tick(delta)
    lod_clock += delta
    if lod_clock >= 0.4:
        lod_clock = 0.0
        _apply_distance_lod()
    _tick_mission()
    _update_prompt()
    _update_hud()

func _move_player(delta: float) -> void:
    var forward := Vector3(-sin(yaw), 0, -cos(yaw))
    var right := Vector3(cos(yaw), 0, -sin(yaw))
    var direction := forward * move_vec.y + right * move_vec.x
    if direction.length() > 1.0:
        direction = direction.normalized()
    player.velocity.x = direction.x * player_speed
    player.velocity.z = direction.z * player_speed
    player.velocity.y -= 19.0 * delta
    if player.is_on_floor() and player.velocity.y < 0.0:
        player.velocity.y = -0.4
    player.move_and_slide()
    if direction.length() > 0.1:
        player.rotation.y = atan2(-direction.x, -direction.z)

func _drive_vehicle(delta: float) -> void:
    vehicle_speed = move_toward(vehicle_speed, move_vec.y * 13.0, 8.0 * delta)
    vehicle.rotation.y -= move_vec.x * delta * clampf(absf(vehicle_speed) * 0.08, 0.0, 1.1)
    var forward := -vehicle.global_transform.basis.z
    vehicle.velocity.x = forward.x * vehicle_speed
    vehicle.velocity.z = forward.z * vehicle_speed
    vehicle.velocity.y -= 19.0 * delta
    if vehicle.is_on_floor() and vehicle.velocity.y < 0.0:
        vehicle.velocity.y = -0.4
    vehicle.move_and_slide()
    if vehicle.is_on_wall() and absf(vehicle_speed)>3.0:
        vehicle_condition=maxf(0.0,vehicle_condition-delta*10.0)
        vehicle_speed=move_toward(vehicle_speed,0.0,delta*4.0)

func _input(event: InputEvent) -> void:
    if event is InputEventScreenTouch:
        if event.pressed and event.position.x > get_viewport().size.x * 0.42:
            touch_look_id = event.index
        elif not event.pressed and event.index == touch_look_id:
            touch_look_id = -1
    elif event is InputEventScreenDrag and event.index == touch_look_id:
        yaw -= event.relative.x * 0.004
        pitch = clampf(pitch - event.relative.y * 0.002, -0.55, 0.2)
    elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_RIGHT):
        yaw -= event.relative.x * 0.004
        pitch = clampf(pitch - event.relative.y * 0.002, -0.55, 0.2)

func _make_mobile_ui() -> void:
    var layer := CanvasLayer.new()
    add_child(layer)
    hud_label = Label.new()
    hud_label.position = Vector2(20, 18)
    hud_label.add_theme_font_size_override("font_size", 22)
    layer.add_child(hud_label)
    _register_ui_layout(hud_label)
    minimap=Control.new()
    minimap.set_script(load("res://minimap.gd"))
    minimap.position=Vector2(1080,18)
    minimap.size=Vector2(175,175)
    layer.add_child(minimap)
    _register_ui_layout(minimap)
    prompt_label = Label.new()
    prompt_label.position = Vector2(20, 108)
    prompt_label.add_theme_font_size_override("font_size", 22)
    prompt_label.add_theme_color_override("font_color", Color(1.0, 0.9, 0.4))
    layer.add_child(prompt_label)
    _register_ui_layout(prompt_label)
    status_label = Label.new()
    status_label.position = Vector2(20, 150)
    status_label.add_theme_font_size_override("font_size", 22)
    status_label.add_theme_color_override("font_color", Color(0.7, 1.0, 0.75))
    layer.add_child(status_label)
    _register_ui_layout(status_label)
    _make_move_button(layer, "◀", Vector2(28, 510), Vector2(-1, 0))
    _make_move_button(layer, "▶", Vector2(208, 510), Vector2(1, 0))
    _make_move_button(layer, "▲", Vector2(118, 420), Vector2(0, 1))
    _make_move_button(layer, "▼", Vector2(118, 600), Vector2(0, -1))
    _make_action_button(layer, "ZIPLA", Vector2(1020, 470), _jump)
    _make_action_button(layer, "KOŞ", Vector2(850, 660), _toggle_run)
    _make_action_button(layer, "KAYDET", Vector2(850, 565), _save_game)
    _make_action_button(layer, "HAVA", Vector2(850, 470), _toggle_weather)
    _make_action_button(layer, "ETKİLEŞ", Vector2(1020, 565), _interact)
    _make_action_button(layer, "ARACA BİN", Vector2(1020, 660), _toggle_vehicle)
    _make_action_button(layer, "GRAFİK", Vector2(680, 660), _cycle_graphics)
    var hint := Label.new()
    hint.text = "YENİKENT • sağ tarafı sürükle: kamera"
    hint.position = Vector2(20, 690)
    hint.add_theme_font_size_override("font_size", 18)
    layer.add_child(hint)
    _register_ui_layout(hint)

func _register_ui_layout(control:Control)->void:
    ui_base_layout[control.get_instance_id()]={"node":control,"position":control.position,"size":control.size}

func _layout_mobile_ui()->void:
    if ui_base_layout.is_empty():return
    var viewport_size=get_viewport().get_visible_rect().size
    var scale_x=viewport_size.x/1280.0
    var scale_y=viewport_size.y/720.0
    var uniform_scale=minf(scale_x,scale_y)
    for entry in ui_base_layout.values():
        var control=entry.node as Control
        if not is_instance_valid(control):continue
        var base_position:Vector2=entry.position
        var base_size:Vector2=entry.size
        control.position=Vector2(base_position.x*scale_x,base_position.y*scale_y)
        if base_size!=Vector2.ZERO:
            control.size=Vector2(base_size.x*uniform_scale,base_size.y*uniform_scale)
        if control is Button:
            (control as Button).add_theme_font_size_override("font_size",maxi(12,int(18*uniform_scale)))
    if is_instance_valid(hud_label):hud_label.add_theme_font_size_override("font_size",maxi(14,int(22*uniform_scale)))
    if is_instance_valid(prompt_label):prompt_label.add_theme_font_size_override("font_size",maxi(14,int(22*uniform_scale)))
    if is_instance_valid(status_label):status_label.add_theme_font_size_override("font_size",maxi(14,int(22*uniform_scale)))

func _make_move_button(layer: CanvasLayer, caption: String, pos: Vector2, axis: Vector2) -> void:
    var button := Button.new()
    button.text = caption
    button.position = pos
    button.size = Vector2(82, 82)
    layer.add_child(button)
    _register_ui_layout(button)
    button.button_down.connect(func(): held_moves[caption] = axis; _refresh_move())
    button.button_up.connect(func(): held_moves.erase(caption); _refresh_move())

func _refresh_move() -> void:
    move_vec = Vector2.ZERO
    for axis in held_moves.values():
        move_vec += axis
    if move_vec.length() > 1.0:
        move_vec = move_vec.normalized()

func _make_action_button(layer: CanvasLayer, caption: String, pos: Vector2, callback: Callable) -> void:
    var button := Button.new()
    button.text = caption
    button.position = pos
    button.size = Vector2(150, 76)
    layer.add_child(button)
    _register_ui_layout(button)
    button.pressed.connect(callback)

func _jump() -> void:
    if driving:
        return
    if player.is_on_floor():
        player.velocity.y = 7.0

func _nearest_interactable(max_distance: float = 4.2) -> Dictionary:
    var origin := vehicle.global_position if driving else player.global_position
    var best: Dictionary = {}
    var best_distance := max_distance
    for item in interactables:
        var distance := origin.distance_to(item.position)
        if distance < best_distance:
            best_distance = distance
            best = item
    return best

func _update_prompt() -> void:
    if driving:
        prompt_label.text = "Araç sürüşü • ETKİLEŞ: araçtan in"
        return
    var item := _nearest_interactable()
    if item.is_empty():
        prompt_label.text = "Yakında etkileşim yok"
    else:
        prompt_label.text = "Yakınında: %s • ETKİLEŞ" % item.name

func _interact() -> void:
    if driving:
        _toggle_vehicle()
        return
    var item := _nearest_interactable()
    if item.is_empty():
        status_label.text = "Bir dükkan, kişi veya araca yaklaş."
        return
    if is_instance_valid(feature_system) and feature_system.handle_interaction(item):
        return
    match item.kind:
        "mission_board":
            if mission_active:
                status_label.text = "Kurye işi zaten aktif. Hedefe git!"
            else:
                mission_active = true
                if is_instance_valid(mission_marker):
                    mission_marker.visible = true
                status_label.text = "Kurye işi başladı! Paket teslim noktasına ulaş."
        "shop":
            if cash >= 80:
                cash -= 80
                hunger = minf(100.0, hunger + 25.0)
                thirst = minf(100.0, thirst + 12.0)
                status_label.text = "Marketten alışveriş yaptın (-₺80)."
            else:
                status_label.text = "Alışveriş için yeterli paran yok."
        "food":
            if cash >= 140:
                cash -= 140
                hunger = minf(100.0, hunger + 45.0)
                status_label.text = "Dürüm yedin (-₺140). Afiyet olsun!"
            else:
                status_label.text = "Yemek için paran yetmiyor."
        "barber":
            status_label.text = "Berber: görünüm değiştirme menüsü sonraki sürümde."
        "home":
            energy = 100.0
            hunger = minf(100.0, hunger + 8.0)
            status_label.text = "Evde dinlendin. Enerjin yenilendi."
        "npc":
            var lines := ["Selam! Yenikent'e hoş geldin.", "Şu caddeyi takip edersen çarşıya ulaşırsın.", "Bugün hava güzel, değil mi?", "Biraz acelem var, sonra konuşuruz."]
            status_label.text = "%s: %s" % [item.name, lines[randi() % lines.size()]]
        "npc_service":
            match String(item.get("role", "")):
                "polis":
                    status_label.text = "Polis memuru: Yenikent'te güvenli kal. Kaybolduysan meydan yönünü tarif edebilirim. Acil durumlarda şehir servisleri menüsünü kullan."
                "doktor":
                    if cash >= 80:
                        cash -= 80
                        energy = minf(100.0, energy + 35.0)
                        if is_instance_valid(feature_system):
                            feature_system.cold = maxf(0.0, feature_system.cold - 35.0)
                            feature_system.illness = maxf(0.0, feature_system.illness - 35.0)
                        status_label.text = "Doktor: Muayene tamamlandı; enerji ve rahatsızlık göstergelerin iyileşti. ₺80 ödendi."
                    else:
                        status_label.text = "Doktor: Muayene ücreti ₺80. Bakiye yetersiz."
                "itfaiye":
                    status_label.text = "İtfaiyeci: Yangın veya duman fark edersen güvenli mesafede kal ve itfaiye çağrısı yap. İstersen ETKİLEŞ ile eğitim amaçlı tatbikat başlat."
                    if is_instance_valid(feature_system):
                        feature_system._dispatch("itfaiye", 16.0)
                _:
                    status_label.text = "%s: Şehir hizmetleri için buradayım." % item.name
        "vehicle":
            _toggle_vehicle()
        _:
            status_label.text = "Burada etkileşim yok."


func set_vehicle_model(model_id:String, reset_condition:bool=true)->void:
    vehicle_model_id=model_id
    var body_sizes={"sedan":Vector3(2.0,0.75,3.8),"hatch":Vector3(1.85,0.72,3.2),"minibus":Vector3(2.25,1.15,5.1),"scooter":Vector3(0.7,0.65,1.8)}
    var collider_sizes={"sedan":Vector3(2.0,1.25,3.8),"hatch":Vector3(1.85,1.15,3.2),"minibus":Vector3(2.25,1.8,5.1),"scooter":Vector3(0.8,1.2,1.8)}
    var cabin_sizes={"sedan":Vector3(1.55,0.65,1.8),"hatch":Vector3(1.45,0.6,1.45),"minibus":Vector3(1.9,0.95,2.8),"scooter":Vector3(0.0,0.0,0.0)}
    if is_instance_valid(vehicle_body_mesh):
        var body_box=vehicle_body_mesh.mesh as BoxMesh
        if is_instance_valid(body_box):body_box.size=body_sizes.get(model_id,body_sizes.sedan)
    if is_instance_valid(vehicle_collision_shape):
        var collision_box=vehicle_collision_shape.shape as BoxShape3D
        if is_instance_valid(collision_box):collision_box.size=collider_sizes.get(model_id,collider_sizes.sedan)
    if is_instance_valid(vehicle_cabin_mesh):
        vehicle_cabin_mesh.visible=model_id!="scooter"
        if model_id!="scooter":
            var cabin_box=vehicle_cabin_mesh.mesh as BoxMesh
            if is_instance_valid(cabin_box):cabin_box.size=cabin_sizes.get(model_id,cabin_sizes.sedan)
    if reset_condition:
        vehicle_condition=100.0
    if is_instance_valid(status_label):status_label.text="Araç modeli: %s"%model_id.capitalize()

func _toggle_vehicle() -> void:
    if driving:
        driving = false
        player.global_position = vehicle.global_position + vehicle.global_transform.basis.x * 2.2 + Vector3(0, 0.4, 0)
        player.visible = true
        vehicle_speed = 0.0
        status_label.text = "Araçtan indin."
        return
    if not vehicle.visible:
        status_label.text = "Araç garajda saklı; garajdan geri çıkar."
        return
    if player.global_position.distance_to(vehicle.global_position) <= 4.2:
        driving = true
        player.visible = false
        status_label.text = "Sedana bindin. Yön tuşlarıyla sür."
    else:
        status_label.text = "Kırmızı sedana yaklaş ve tekrar bas."

func _update_hud() -> void:
    if not is_instance_valid(hud_label):
        return
    var hour := int(world_time)
    var minute := int((world_time - float(hour)) * 60.0)
    var mode := ("ARABA %d%%" % int(vehicle_condition)) if driving else ("KOŞU" if running else "YAYA")
    var actor_position := vehicle.global_position if driving else player.global_position
    var mission_text := "Kurye teslimatı: %.0f m" % actor_position.distance_to(mission_target) if mission_active else "İş panosundan kurye görevi al"
    var extra: String = feature_system.hud_suffix() if is_instance_valid(feature_system) else ""
    hud_label.text = "YENİKENT  •  %02d:%02d  •  ₺%d  •  %s\nAçlık %d%%  Susuzluk %d%%  Enerji %d%%\n%s\n%s" % [hour, minute, cash, mode, int(hunger), int(thirst), int(energy), mission_text, extra]


func _make_mission_board() -> void:
    _named_building(Vector3(-2, 1.4, 5), Vector3(1.5, 2.8, 1.5), Color(0.25, 0.28, 0.32), "İŞ PANOSU", "mission_board")
    interactables.append({"name": "Kurye işi panosu", "kind": "mission_board", "position": mission_board_position})
    mission_marker = MeshInstance3D.new()
    var marker_mesh := CylinderMesh.new()
    marker_mesh.top_radius = 0.65
    marker_mesh.bottom_radius = 0.65
    marker_mesh.height = 0.18
    mission_marker.mesh = marker_mesh
    var marker_mat := StandardMaterial3D.new()
    marker_mat.albedo_color = Color(1.0, 0.78, 0.12)
    marker_mat.emission_enabled = true
    marker_mat.emission = Color(0.8, 0.5, 0.05)
    mission_marker.material_override = marker_mat
    mission_marker.position = mission_target + Vector3(0, 0.12, 0)
    mission_marker.visible = false
    add_child(mission_marker)

func _tick_mission() -> void:
    if not mission_active:
        return
    var actor_position := vehicle.global_position if driving else player.global_position
    if actor_position.distance_to(mission_target) < 3.5:
        mission_active = false
        cash += mission_reward
        hunger = maxf(0.0, hunger - 5.0)
        if is_instance_valid(mission_marker):
            mission_marker.visible = false
        status_label.text = "Teslimat tamamlandı! +₺%d kazandın." % mission_reward

func _toggle_run() -> void:
    if driving:
        status_label.text = "Araçtayken koşu modu kullanılamaz."
        return
    running = not running
    player_speed = 9.0 if running else 5.5
    status_label.text = "Koşu modu açıldı." if running else "Normal yürüyüş."


func _save_game() -> void:
    var save_data := ConfigFile.new()
    save_data.set_value("meta", "save_version", 2)
    save_data.set_value("player", "cash", cash)
    save_data.set_value("player", "hunger", hunger)
    save_data.set_value("player", "thirst", thirst)
    save_data.set_value("player", "energy", energy)
    save_data.set_value("player", "world_time", world_time)
    save_data.set_value("player", "outfit_index", outfit_index)
    save_data.set_value("player", "hair_style_index", hair_style_index)
    save_data.set_value("world", "weather_rain", weather_rain)
    save_data.set_value("player", "position", player.global_position)
    save_data.set_value("mission", "active", mission_active)
    save_data.set_value("mission", "target", mission_target)
    save_data.set_value("vehicle", "position", vehicle.global_position)
    save_data.set_value("vehicle", "model_id", vehicle_model_id)
    save_data.set_value("vehicle", "condition", vehicle_condition)
    if is_instance_valid(feature_system):
        feature_system.save_to_config(save_data)
    var result := save_data.save("user://yenikent_save.cfg")
    status_label.text = "Oyun kaydedildi." if result == OK else "Kayıt sırasında hata oluştu."

func _load_game() -> void:
    var save_data := ConfigFile.new()
    if save_data.load("user://yenikent_save.cfg") != OK:
        return
    # Defensive loading: clamp persisted values so damaged/edited saves cannot break HUD or gameplay.
    cash = clampi(int(save_data.get_value("player", "cash", cash)), 0, 999999999)
    hunger = clampf(float(save_data.get_value("player", "hunger", hunger)), 0.0, 100.0)
    thirst = clampf(float(save_data.get_value("player", "thirst", thirst)), 0.0, 100.0)
    energy = clampf(float(save_data.get_value("player", "energy", energy)), 0.0, 100.0)
    world_time = fposmod(float(save_data.get_value("player", "world_time", world_time)), 24.0)
    outfit_index = posmod(int(save_data.get_value("player", "outfit_index", outfit_index)), 5)
    hair_style_index = posmod(int(save_data.get_value("player", "hair_style_index", hair_style_index)), 4)
    weather_rain = bool(save_data.get_value("world", "weather_rain", weather_rain))
    _set_rain_effect(weather_rain)
    var outfit_colors := [Color(0.16, 0.34, 0.82), Color(0.78, 0.22, 0.18), Color(0.2, 0.55, 0.28), Color(0.82, 0.62, 0.18), Color(0.24, 0.24, 0.28)]
    if is_instance_valid(player_body_material):
        player_body_material.albedo_color = outfit_colors[outfit_index % outfit_colors.size()]
    _apply_hair_style()
    player.global_position = save_data.get_value("player", "position", player.global_position)
    mission_active=bool(save_data.get_value("mission","active",mission_active))
    mission_target=save_data.get_value("mission","target",mission_target)
    if is_instance_valid(mission_marker):mission_marker.visible=mission_active
    vehicle.global_position = save_data.get_value("vehicle", "position", vehicle.global_position)
    set_vehicle_model(String(save_data.get_value("vehicle","model_id",vehicle_model_id)),false)
    vehicle_condition=clampf(float(save_data.get_value("vehicle","condition",vehicle_condition)),0.0,100.0)
    if is_instance_valid(feature_system):
        feature_system.load_from_config(save_data)
        var stored=bool(feature_system.vehicle_stored)
        vehicle.visible=not stored
        vehicle_collision_shape.disabled=stored


func _make_street_props() -> void:
    for x in range(-4, 5):
        for z in range(-4, 5):
            var road_x := float(x) * 24.0
            var road_z := float(z) * 24.0
            if abs(x) < 4 and abs(z) < 4:
                _box(Vector3(road_x + 4.0, 0.06, road_z), Vector3(0.18, 0.08, 20), Color(0.82, 0.78, 0.62))
            if (x + z) % 2 == 0 and abs(x) < 4 and abs(z) < 4:
                _make_tree(Vector3(road_x + 12.0, 0, road_z + 11.0))
            if x % 2 == 0 and z % 2 == 0:
                _make_lamp(Vector3(road_x - 4.2, 0, road_z - 4.2))

func _make_tree(pos: Vector3) -> void:
    _box(pos + Vector3(0, 1.0, 0), Vector3(0.35, 2.0, 0.35), Color(0.32, 0.2, 0.1))
    var crown := MeshInstance3D.new()
    var mesh := SphereMesh.new()
    mesh.radius = 1.25
    mesh.height = 2.5
    crown.mesh = mesh
    var mat := StandardMaterial3D.new()
    mat.albedo_color = [Color(0.15, 0.42, 0.18), Color(0.2, 0.5, 0.22), Color(0.24, 0.44, 0.16)][randi() % 3]
    crown.material_override = mat
    crown.position = pos + Vector3(0, 2.6, 0)
    add_child(crown)

func _make_lamp(pos: Vector3) -> void:
    _box(pos + Vector3(0, 2.4, 0), Vector3(0.16, 4.8, 0.16), Color(0.2, 0.22, 0.24))
    _box(pos + Vector3(0.55, 4.65, 0), Vector3(1.1, 0.14, 0.14), Color(0.2, 0.22, 0.24))
    var bulb := OmniLight3D.new()
    bulb.light_color = Color(1.0, 0.78, 0.52)
    bulb.light_energy = 0.0
    bulb.omni_range = 7.0
    bulb.position = pos + Vector3(1.05, 4.55, 0)
    add_child(bulb)

func _tick_npc_agents(delta:float)->void:
    var actor_position:Vector3 = vehicle.global_position if driving else player.global_position
    for agent in npc_agents:
        var npc_node:MeshInstance3D=agent.node
        agent.panic_cooldown=maxf(0.0,float(agent.get("panic_cooldown",0.0))-delta)
        # Pedestrians react to a player sprinting very close, then return to their local route.
        if running and not driving and actor_position.distance_to(npc_node.global_position)<2.4 and not bool(agent.get("panic",false)) and float(agent.panic_cooldown)<=0.0:
            agent.panic=true
            agent.panic_timer=2.2
            agent.panic_cooldown=5.0
        if bool(agent.get("panic",false)):
            var player_pos=player.global_position
            var flee=Vector3(npc_node.global_position.x-player_pos.x,0,npc_node.global_position.z-player_pos.z).normalized()
            if flee.length()<0.1:flee=Vector3.RIGHT
            agent.direction=flee
            npc_node.position+=flee*delta*1.45
            agent.panic_timer=maxf(0.0,float(agent.get("panic_timer",0.0))-delta)
            if float(agent.panic_timer)<=0.0:
                agent.panic=false
                agent.timer=0.4
                agent.goal=agent.home
            if flee.length()>0.1:npc_node.rotation.y=atan2(-flee.x,-flee.z)
            continue
        agent.timer=float(agent.timer)-delta
        var home:Vector3=agent.home
        var goal:Vector3=agent.get("goal",home)
        var to_goal=Vector3(goal.x-npc_node.position.x,0,goal.z-npc_node.position.z)
        if to_goal.length()<1.0 or agent.timer<=0.0:
            var offset=Vector3(randf_range(-7.0,7.0),0,randf_range(-7.0,7.0))
            goal=home+offset
            agent.goal=goal
            agent.timer=randf_range(3.0,7.0)
            to_goal=Vector3(goal.x-npc_node.position.x,0,goal.z-npc_node.position.z)
        if Vector2(npc_node.position.x-home.x,npc_node.position.z-home.z).length()>10.0:
            goal=home
            agent.goal=home
            to_goal=Vector3(home.x-npc_node.position.x,0,home.z-npc_node.position.z)
        agent.direction=to_goal.normalized()
        npc_node.position+=agent.direction*delta*0.85
        if agent.direction.length()>0.1:npc_node.rotation.y=atan2(-agent.direction.x,-agent.direction.z)

func _update_day_night() -> void:
    if not is_instance_valid(sun_light) or not is_instance_valid(world_environment):
        return
    var daylight := clampf(sin((world_time - 6.0) * PI / 12.0), 0.08, 1.0)
    sun_light.light_energy = 0.12 + daylight * (0.95 if not weather_rain else 0.45)
    sun_light.rotation_degrees.x = -90.0 + world_time * 15.0
    world_environment.environment.ambient_light_energy = 0.18 + daylight * 0.55

func _cycle_graphics() -> void:
    graphics_profile = (graphics_profile + 1) % 3
    _apply_graphics_profile()
    var names := ["DÜŞÜK", "ORTA", "YÜKSEK"]
    status_label.text = "Grafik profili: %s" % names[graphics_profile]

func _apply_graphics_profile() -> void:
    Engine.max_fps = [30, 45, 60][graphics_profile]
    if is_instance_valid(world_environment):
        var env := world_environment.environment
        env.glow_enabled = false
        env.ssao_enabled = false
        env.ssil_enabled = false
        env.ambient_light_energy = [0.48, 0.58, 0.68][graphics_profile]
    if is_instance_valid(sun_light):
        sun_light.shadow_enabled = graphics_profile == 2
    var ranges := [70.0, 115.0, 175.0]
    for node in find_children("*", "MeshInstance3D", true, false):
        var mesh_node := node as MeshInstance3D
        mesh_node.visibility_range_end = ranges[graphics_profile]
        mesh_node.visibility_range_fade_mode = GeometryInstance3D.VISIBILITY_RANGE_FADE_DISABLED

func _apply_distance_lod() -> void:
    if not is_instance_valid(player) or not is_instance_valid(vehicle):
        return
    var origin := vehicle.global_position if driving else player.global_position
    var npc_range: float = [28.0, 48.0, 70.0][graphics_profile]
    for agent in npc_agents:
        var npc_node: MeshInstance3D = agent.node
        npc_node.visible = origin.distance_to(npc_node.global_position) <= npc_range

func _toggle_weather()->void:
    weather_rain=not weather_rain
    if is_instance_valid(world_environment):
        world_environment.environment.ambient_light_color=Color(0.48,0.55,0.68) if weather_rain else Color(0.72,0.78,0.9)
    _set_rain_effect(weather_rain)
    status_label.text="Yağmurlu hava başladı." if weather_rain else "Hava açıldı."

func _set_rain_effect(enabled:bool)->void:
    if not is_instance_valid(rain_particles):
        rain_particles=GPUParticles3D.new()
        rain_particles.amount=260
        rain_particles.lifetime=1.35
        rain_particles.local_coords=true
        rain_particles.visibility_aabb=AABB(Vector3(-18,-12,-18),Vector3(36,28,36))
        var process=ParticleProcessMaterial.new()
        process.direction=Vector3(0,-1,0)
        process.spread=4.0
        process.initial_velocity_min=10.0
        process.initial_velocity_max=13.0
        process.gravity=Vector3(0,-9.8,0)
        process.emission_shape=ParticleProcessMaterial.EMISSION_SHAPE_BOX
        process.emission_box_extents=Vector3(14,5,14)
        rain_particles.process_material=process
        var drop=QuadMesh.new()
        drop.size=Vector2(0.025,0.45)
        rain_particles.draw_pass_1=drop
        var material=StandardMaterial3D.new()
        material.albedo_color=Color(0.68,0.78,0.95,0.58)
        material.transparency=BaseMaterial3D.TRANSPARENCY_ALPHA
        drop.material=material
        add_child(rain_particles)
    rain_particles.emitting=enabled
    rain_particles.visible=enabled



func play_emote(index:int)->void:
    emote_kind=clampi(index,0,7)
    emote_timer=1.7

func _animate_player(delta:float)->void:
    if not is_instance_valid(player_visual):return
    var moving=move_vec.length()>0.08 and not driving
    var target_bob=sin(stats_clock*10.0)*0.045 if moving else 0.0
    player_visual.position.y=move_toward(player_visual.position.y,target_bob,delta*0.35)
    player_visual.rotation.z=move_toward(player_visual.rotation.z,-move_vec.x*0.07 if moving else 0.0,delta*0.8)
    player_visual.rotation.x=move_toward(player_visual.rotation.x,0.0,delta*0.8)
    player_visual.scale=Vector3.ONE
    if emote_timer>0.0:
        emote_timer=maxf(0.0,emote_timer-delta)
        match emote_kind:
            0:player_visual.rotation.z=sin(emote_timer*8.0)*0.16
            1:player_visual.rotation.x=0.12
            2:player_visual.position.y=0.10+sin(emote_timer*10.0)*0.035
            3:player_visual.rotation.z=0.18;player_visual.position.y=-0.04
            4:player_visual.rotation.z=-0.14;player_visual.position.y=-0.03
            5:player_visual.scale.y=0.62;player_visual.position.y=-0.2
            6:player_visual.rotation.x=0.18;player_visual.position.y=0.04
            7:player_visual.rotation.x=0.08;player_visual.position.y=0.06

func apply_hair_style(index:int)->void:
    hair_style_index=clampi(index,0,3)
    _apply_hair_style()

func _apply_hair_style()->void:
    if not is_instance_valid(hair_visual) or not is_instance_valid(hair_material):return
    var scales=[Vector3(1.0,0.52,1.0),Vector3(1.15,0.78,1.1),Vector3(1.3,1.0,1.3),Vector3(0.85,0.4,1.0)]
    var colors=[Color(0.18,0.12,0.08),Color(0.28,0.16,0.08),Color(0.08,0.07,0.06),Color(0.42,0.28,0.14)]
    hair_visual.scale=scales[hair_style_index%scales.size()]
    hair_material.albedo_color=colors[hair_style_index%colors.size()]
    hair_visual.visible=hair_style_index!=3

func change_outfit_to(index:int)->void:
    var selected=clampi(index,0,4)
    if selected==outfit_index:
        status_label.text="Bu kıyafet zaten üzerinde."
        return
    if cash<250:
        status_label.text="Yeni kıyafet için ₺250 gerekiyor."
        return
    cash-=250
    outfit_index=selected
    var outfit_colors := [Color(0.16, 0.34, 0.82), Color(0.78, 0.22, 0.18), Color(0.2, 0.55, 0.28), Color(0.82, 0.62, 0.18), Color(0.24, 0.24, 0.28)]
    if is_instance_valid(player_body_material):
        player_body_material.albedo_color=outfit_colors[outfit_index]
    status_label.text="Kıyafet seçildi; ₺250 ödendi."
    _update_hud()

func _change_outfit(kind:int)->void:
    change_outfit_to((outfit_index+1)%5)

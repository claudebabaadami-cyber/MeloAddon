extends Control

var player_world_position:Vector3=Vector3.ZERO
var navigation_target:Vector3=Vector3.ZERO
var navigation_active:bool=false
var map_extent:float=120.0

func set_player_world_position(position:Vector3)->void:
    player_world_position=position
    queue_redraw()

func set_navigation_target(position:Vector3,active:bool)->void:
    navigation_target=position
    navigation_active=active
    queue_redraw()

func _draw()->void:
    draw_rect(Rect2(Vector2.ZERO,size),Color(0.08,0.1,0.12,0.88),true)
    draw_rect(Rect2(Vector2.ZERO,size),Color(0.75,0.78,0.82,0.9),false,2.0)
    var margin=10.0
    var map_size=size-Vector2(margin*2.0,margin*2.0)
    for i in range(-4,5):
        var offset=(float(i)*24.0+map_extent)/(map_extent*2.0)
        var x=margin+offset*map_size.x
        var z=margin+offset*map_size.y
        draw_line(Vector2(x,margin),Vector2(x,margin+map_size.y),Color(0.22,0.24,0.27,0.95),3.0)
        draw_line(Vector2(margin,z),Vector2(margin+map_size.x,z),Color(0.22,0.24,0.27,0.95),3.0)
    var px=margin+clampf((player_world_position.x+map_extent)/(map_extent*2.0),0.0,1.0)*map_size.x
    var py=margin+clampf((player_world_position.z+map_extent)/(map_extent*2.0),0.0,1.0)*map_size.y
    if navigation_active:
        var tx=margin+clampf((navigation_target.x+map_extent)/(map_extent*2.0),0.0,1.0)*map_size.x
        var ty=margin+clampf((navigation_target.z+map_extent)/(map_extent*2.0),0.0,1.0)*map_size.y
        draw_line(Vector2(px,py),Vector2(tx,ty),Color(1.0,0.78,0.18,0.95),2.0)
        draw_circle(Vector2(tx,ty),4.5,Color(1.0,0.78,0.18))
    draw_circle(Vector2(px,py),6.0,Color(0.25,0.85,1.0))
    draw_circle(Vector2(px,py),8.0,Color(0.8,0.95,1.0),false,1.5)

extends Node
# Yenikent mobile gameplay prototype: daily life, social/economy, transport and services.
var game
var panel:Panel
var inside=false
var outside_pos=Vector3.ZERO
var room_origin=Vector3(500,0,500)
var current_home_id:String="OYUNCU EVİ"
var home_origins:Dictionary={"OYUNCU EVİ":Vector3(500,0,500),"MÜSTAKİL EV":Vector3(600,0,500),"APARTMAN EVİ":Vector3(700,0,500),"VİLLA":Vector3(800,0,500),"KONUT":Vector3(900,0,500)}
var built_room_ids:Dictionary={}
var debt=0
var friends={"Murat":15,"Ayşe":20,"Efe":10}
var traits={"Murat":"yardımsever","Ayşe":"şüpheci","Efe":"aceleci","Selin":"korkak"}
var wanted=0
var wanted_left=0.0
var taxi_left=0.0
var taxi_arrived=false
var taxi_vehicle:Node3D
var taxi_target:Vector3=Vector3.ZERO
var bill=0
var water=0.0
var electricity=0.0
var bill_clock=0.0
var bill_overdue_time=0.0
var power_cut=false
var water_cut=false
var cold=0.0
var illness=0.0
var focus_left=0.0
var focus_cooldown=0.0
var events:Array[Dictionary]=[]
var room_built=false
var colors=[Color(0.16,0.34,0.82),Color(0.78,0.22,0.18),Color(0.2,0.55,0.28),Color(0.82,0.62,0.18),Color(0.24,0.24,0.28)]
var inventory:Dictionary={"su":2,"ekmek":2,"telefon":1}
var job_progress:Dictionary={"kurye":0,"temizlik":0,"market":0}
var active_job:String=""
var job_target:Vector3=Vector3.ZERO
var job_panel:Panel
var job_layer:CanvasLayer

var commerce_panel:Panel
var commerce_layer:CanvasLayer
var owned_cars:Array[String]=["sedan"]
var vehicle_stored:bool=false
var home_furniture:Array[String]=["yatak","koltuk"]

func _commerce_ui()->void:
    if is_instance_valid(commerce_layer):return
    commerce_layer=CanvasLayer.new()
    add_child(commerce_layer)
    commerce_panel=Panel.new()
    commerce_panel.position=Vector2(840,95)
    commerce_panel.size=Vector2(390,520)
    commerce_layer.add_child(commerce_panel)

func _commerce_clear()->void:
    _commerce_ui()
    for child in commerce_panel.get_children():child.queue_free()

func _commerce_button(label:String,y:float,callback:Callable)->void:
    var b=Button.new()
    b.text=label
    b.position=Vector2(12,y)
    b.size=Vector2(360,46)
    commerce_panel.add_child(b)
    b.pressed.connect(callback)

func _commerce_close()->void:
    commerce_panel.visible=false


func _open_accessory_shop()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="TELEFONCU • AKSESUAR"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    var stock:Array[Dictionary]=[{"name":"Telefon kılıfı","item":"telefon_kilifi","price":180},{"name":"Kulaklık","item":"kulaklik","price":320},{"name":"Powerbank","item":"powerbank","price":260}]
    for i in range(stock.size()):
        var it:Dictionary=stock[i]
        var selected_item:Dictionary=it
        _commerce_button(String(it.name)+" • ₺"+str(it.price),52.0+float(i)*58.0,func():_buy_accessory(selected_item))
    _commerce_button("KAPAT",270,_commerce_close)

func _buy_accessory(it:Dictionary)->void:
    var price=int(it.price)
    if game.cash<price:
        _say("Aksesuar için ₺%d gerekiyor."%price)
        return
    game.cash-=price
    var item=String(it.item)
    inventory[item]=int(inventory.get(item,0))+1
    _say("%s satın alındı; çantadaki adet %d."%[String(it.name),int(inventory[item])])
    _refresh_hud()

func _open_market()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="MAHALLE DÜKKÂNI"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    var stock:Array[Dictionary]=[{"label":"Su • ₺25","item":"su","price":25,"thirst":20},{"label":"Simit • ₺35","item":"simit","price":35,"hunger":18},{"label":"Sandviç • ₺80","item":"sandviç","price":80,"hunger":30},{"label":"Ayran • ₺35","item":"ayran","price":35,"thirst":24},{"label":"Fındık • ₺90","item":"fındık","price":90,"hunger":12}]
    for i in range(stock.size()):
        var it:Dictionary=stock[i]
        var selected_item:Dictionary=it
        _commerce_button(String(it.label),48.0+i*54.0,func():_purchase_item(selected_item))
    _commerce_button("KAPAT",330,_commerce_close)

func _purchase_item(it:Dictionary)->void:
    var price=int(it.price)
    if game.cash<price:
        _say("Bakiye yetersiz: ₺%d gerekiyor."%price)
        return
    game.cash-=price
    var item_name=String(it.item)
    inventory[item_name]=int(inventory.get(item_name,0))+1
    _say("%s satın alındı ve çantaya eklendi. Adet: %d."%[item_name,int(inventory[item_name])])
    _refresh_hud()

func _open_car_dealer()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="KURGUSAL ARAÇ GALERİSİ"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    var cars:Array[Dictionary]=[{"id":"sedan","label":"Klasik sedan • ₺0","price":0},{"id":"hatch","label":"Hatchback • ₺4200","price":4200},{"id":"minibus","label":"Minibüs • ₺7800","price":7800},{"id":"scooter","label":"Scooter • ₺2600","price":2600}]
    for i in range(cars.size()):
        var car:Dictionary=cars[i]
        var selected_car:Dictionary=car
        var label=String(car.label)+(" • SAHİP" if owned_cars.has(String(car.id)) else "")
        _commerce_button(label,48.0+i*58.0,func():_purchase_car(selected_car))
    _commerce_button("KAPAT",330,_commerce_close)

func _purchase_car(car:Dictionary)->void:
    var id=String(car.id)
    if owned_cars.has(id):
        game.set_vehicle_model(id)
        _say("%s seçildi. Garajda saklama veya sürüş yapabilirsin."%id.capitalize())
        return
    var price=int(car.price)
    if game.cash<price:
        _say("Araç için ₺%d gerekiyor."%price)
        return
    game.cash-=price
    owned_cars.append(id)
    game.set_vehicle_model(id)
    _say("%s satın alındı ve aktif araç olarak seçildi."%id.capitalize())
    _refresh_hud()

func _open_garage()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="GARAJ • SERVİS"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    _commerce_button("Aracı sakla",52,_store_vehicle)
    _commerce_button("Aracı geri çıkar",106,_retrieve_vehicle)
    _commerce_button("Onarım • ₺250",160,_repair_vehicle)
    for i in range(owned_cars.size()):
        var model=String(owned_cars[i])
        var selected_model:String=model
        _commerce_button("Aktif aracı seç: "+model.capitalize(),214.0+float(i)*52.0,func():game.set_vehicle_model(selected_model))
    _commerce_button("KAPAT",430,_commerce_close)

func _store_vehicle()->void:
    if game.driving:
        _say("Önce araçtan in.")
        return
    if vehicle_stored:
        _say("Araç zaten garajda saklı.")
        return
    game.vehicle.visible=false
    game.vehicle_collision_shape.disabled=true
    vehicle_stored=true
    _say("Araç garajda saklandı.")
    _refresh_hud()

func _retrieve_vehicle()->void:
    if not vehicle_stored:
        _say("Araç zaten dışarıda.")
        return
    game.vehicle.global_position=game.player.global_position+Vector3(3,0.5,0)
    game.vehicle.velocity=Vector3.ZERO
    game.vehicle.visible=true
    game.vehicle_collision_shape.disabled=false
    vehicle_stored=false
    _say("Araç garajdan çıkarıldı.")
    _refresh_hud()

func _repair_vehicle()->void:
    if game.vehicle_condition>=100.0:
        _say("Araçta onarım gerektiren durum yok.")
        return
    if game.cash<250:
        _say("Onarım ücreti ₺250; bakiye yetersiz.")
        return
    game.cash-=250
    game.vehicle_condition=100.0
    _say("Araç onarıldı. Durum %100; ₺250 ödendi.")
    _refresh_hud()

func _open_home_decor()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="EV DEKOR MAĞAZASI"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    var stock:Array[Dictionary]=[{"name":"Masa","price":120},{"name":"Bitki","price":80},{"name":"Lamba","price":100},{"name":"Kitaplık","price":240},{"name":"Koltuk","price":180}]
    for i in range(stock.size()):
        var it:Dictionary=stock[i]
        var selected_item:Dictionary=it
        _commerce_button(String(it.name)+" • ₺"+str(it.price),48.0+i*54.0,func():_buy_decor(selected_item))
    _commerce_button("KAPAT",330,_commerce_close)

func _buy_decor(it:Dictionary)->void:
    var price=int(it.price)
    if game.cash<price:
        _say("Dekor için ₺%d gerekiyor."%price)
        return
    game.cash-=price
    var old_home_id=current_home_id
    var old_room_origin=room_origin
    current_home_id="OYUNCU EVİ"
    room_origin=home_origins[current_home_id]
    var room_was_built=bool(built_room_ids.get(current_home_id,false))
    home_furniture.append(String(it.name))
    _build_room()
    if room_was_built:_spawn_decor(String(it.name),home_furniture.size()-1)
    current_home_id=old_home_id
    room_origin=old_room_origin
    _say("%s evine eklendi. Mobilya sayısı: %d."%[String(it.name),home_furniture.size()])
    _refresh_hud()

func _spawn_decor(item_name:String,index:int)->void:
    var slot=index-2
    var x=-4.5+float(slot%4)*3.0
    var z=1.0+float(int(slot/4))*2.5
    var size=Vector3(1.2,0.8,0.8)
    var color=Color(0.48,0.32,0.2)
    match item_name:
        "Masa":size=Vector3(1.6,0.9,1.0);color=Color(0.42,0.26,0.14)
        "Bitki":size=Vector3(0.55,1.1,0.55);color=Color(0.18,0.48,0.22)
        "Lamba":size=Vector3(0.35,1.4,0.35);color=Color(0.82,0.72,0.42)
        "Kitaplık":size=Vector3(1.2,1.8,0.45);color=Color(0.36,0.22,0.14)
        "Koltuk":size=Vector3(1.8,0.9,0.9);color=Color(0.24,0.32,0.58)
    game._box(room_origin+Vector3(x,size.y/2.0,z),size,color)

func _open_inventory()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="ÇANTA • EŞYA KULLAN"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    var scroll=ScrollContainer.new()
    scroll.position=Vector2(12,48)
    scroll.size=Vector2(360,360)
    commerce_panel.add_child(scroll)
    var list=VBoxContainer.new()
    list.size_flags_horizontal=Control.SIZE_EXPAND_FILL
    scroll.add_child(list)
    for key in inventory.keys():
        var item_name=String(key)
        var count=int(inventory[key])
        if count<=0:continue
        var selected_name:String=item_name
        var b=Button.new()
        b.text=item_name+" × "+str(count)+" • KULLAN"
        b.custom_minimum_size=Vector2(330,46)
        list.add_child(b)
        b.pressed.connect(func():_use_inventory_item(selected_name))
    _commerce_button("KAPAT",430,_commerce_close)

func _use_inventory_item(item_name:String)->void:
    var count=int(inventory.get(item_name,0))
    if count<=0:
        _say("Bu eşyadan çantada yok.")
        return
    var hunger_gain:float=0.0
    var thirst_gain:float=0.0
    match item_name:
        "su":thirst_gain=28.0;game.play_emote(6)
        "ayran":thirst_gain=22.0;hunger_gain=6.0;game.play_emote(6)
        "ekmek":hunger_gain=24.0;game.play_emote(7)
        "simit":hunger_gain=18.0;game.play_emote(7)
        "sandviç":hunger_gain=32.0;game.play_emote(7)
        "fındık":hunger_gain=12.0;game.play_emote(7)
        "yemek":hunger_gain=42.0;thirst_gain=8.0;game.play_emote(7)
        _:
            _say("%s dekor/aksesuar eşyası; tüketilemiyor."%item_name)
            return
    inventory[item_name]=count-1
    game.hunger=minf(100.0,game.hunger+hunger_gain)
    game.thirst=minf(100.0,game.thirst+thirst_gain)
    _say("%s kullanıldı. Açlık +%d, susuzluk +%d."%[item_name,int(hunger_gain),int(thirst_gain)])
    _refresh_hud()
    _open_inventory()

func _open_jobs()->void:
    if not is_instance_valid(job_layer):
        job_layer=CanvasLayer.new()
        add_child(job_layer)
        job_panel=Panel.new()
        job_panel.position=Vector2(850,100)
        job_panel.size=Vector2(360,500)
        job_layer.add_child(job_panel)
    for child in job_panel.get_children():child.queue_free()
    job_panel.visible=true
    var opts=[["Kurye teslimatı • ₺450","kurye"],["Mahalle temizliği • ₺300","temizlik"],["Market raf düzeni • ₺250","market"],["Kütüphane kitap teslimi • ₺280","kitap"],["Eczane paket taşıma • ₺320","eczane"],["Otobüs durağı bilgilendirme • ₺220","durak"],["Kafe sipariş teslimi • ₺260","kafe"],["Park bakım desteği • ₺300","park"],["Mahalle yönlendirme • ₺200","rehber"],["Ev eşyası taşıma • ₺380","tasima"]]
    for i in range(opts.size()):
        var b=Button.new()
        b.text=opts[i][0];b.position=Vector2(10,12+i*65);b.size=Vector2(330,55)
        job_panel.add_child(b)
        var job=String(opts[i][1])
        var selected_job:String=job
        b.pressed.connect(func():_start_job(selected_job))
    var close=Button.new()
    close.text="KAPAT";close.position=Vector2(10,440);close.size=Vector2(330,42)
    job_panel.add_child(close);close.pressed.connect(func():job_panel.visible=false)

func _start_job(job:String)->void:
    if not active_job.is_empty():
        _say("Önce aktif görevi tamamla: %s."%active_job.capitalize())
        return
    active_job=job
    # Fixed, named destinations make each job type readable and reproducible.
    var destinations:Dictionary={
        "kurye":Vector3(42,0,42),
        "temizlik":Vector3(-42,0,42),
        "market":Vector3(10,0,-2),
        "kitap":Vector3(-66,0,-42),
        "eczane":Vector3(42,0,-18),
        "durak":Vector3(42,0,-42),
        "kafe":Vector3(34,0,10),
        "park":Vector3(-24,0,48),
        "rehber":Vector3(0,0,0),
        "tasima":Vector3(10,0,-22)
    }
    job_target=destinations.get(job,Vector3(0,0,0))
    job_panel.visible=false
    _say("%s görevi başladı. Hedef konum: X %.0f, Z %.0f."%[job.capitalize(),job_target.x,job_target.z])

func _tick_jobs()->void:
    if active_job.is_empty():return
    var actor=game.vehicle.global_position if game.driving else game.player.global_position
    if actor.distance_to(job_target)<4.0:
        var payouts={"kurye":450,"temizlik":300,"market":250,"kitap":280,"eczane":320,"durak":220,"kafe":260,"park":300,"rehber":200,"tasima":380}
        var reward=int(payouts.get(active_job,200))
        game.cash+=reward
        job_progress[active_job]=int(job_progress.get(active_job,0))+1
        _say("Görev tamamlandı: +₺%d. Tamamlanan: %d."%[reward,int(job_progress[active_job])])
        active_job=""


func setup(root)->void:
    game=root
    _create_points()
    _create_citizens()
    _create_menu()

func _create_points()->void:
    var entries=[
        ["KURUYEMİŞÇİ","nuts",Vector3(42,2.4,18),Color(0.65,0.42,0.18)],["TELEFONCU","phone",Vector3(-42,2.4,18),Color(0.25,0.48,0.72)],
        ["ECZANE","pharmacy",Vector3(42,2.4,-18),Color(0.82,0.82,0.78)],["HASTANE","hospital",Vector3(-42,3.2,-18),Color(0.82,0.82,0.84)],
        ["KARAKOL","police",Vector3(66,3,18),Color(0.24,0.34,0.58)],["İTFAİYE","firestation",Vector3(-66,3,18),Color(0.72,0.18,0.12)],
        ["BANKA","bank",Vector3(66,3,-18),Color(0.32,0.48,0.38)],["AVM","mall",Vector3(-66,3.2,-18),Color(0.58,0.52,0.72)],
        ["ZURNA DÜRÜM","food",Vector3(42,2.5,42),Color(0.78,0.32,0.18)],["HAMBURGER","food",Vector3(-42,2.5,42),Color(0.72,0.48,0.22)],
        ["OTOPARK","parking",Vector3(66,2,-42),Color(0.35,0.38,0.42)],["GARAJ","garage",Vector3(-66,2.4,42),Color(0.3,0.34,0.38)],
        ["OTOBÜS DURAĞI","bus",Vector3(42,1.8,-42),Color(0.22,0.52,0.68)],["TAKSİ DURAĞI","taxi",Vector3(-42,1.8,-42),Color(0.82,0.68,0.12)],
        ["KIYAFETÇİ","clothes",Vector3(66,2.4,-42),Color(0.48,0.3,0.62)],["BERBER","barber",Vector3(-66,2.4,-42),Color(0.28,0.52,0.32)],
        ["MÜSTAKİL EV","home",Vector3(90,2.5,42),Color(0.72,0.58,0.42)],["APARTMAN EVİ","home",Vector3(-90,2.5,42),Color(0.62,0.68,0.72)],
        ["VİLLA","home",Vector3(90,2.5,-42),Color(0.78,0.74,0.62)],["KONUT","home",Vector3(-90,2.5,-42),Color(0.72,0.62,0.58)]]
    for e in entries:
        game._named_building(e[2],Vector3(7,5.0 if e[1]=="home" else 4.8,7),e[3],e[0],e[1])
    _service_car("POLİS ARACI",Vector3(18,0.55,-48),Color(0.18,0.28,0.68))
    _service_car("AMBULANS",Vector3(30,0.55,-48),Color(0.86,0.86,0.88))
    _service_car("İTFAİYE",Vector3(42,0.55,-48),Color(0.72,0.12,0.1))

func _service_car(label:String,pos:Vector3,col:Color)->void:
    game._box(pos,Vector3(2,0.85,4),col)
    game._box(pos+Vector3(0,0.62,-0.1),Vector3(1.5,0.65,1.8),Color(0.22,0.28,0.34))
    game._box(pos+Vector3(0,1.12,0),Vector3(0.9,0.18,0.45),Color(0.12,0.38,0.95))
    game.interactables.append({"name":label,"kind":"service_vehicle","position":Vector3(pos.x,0,pos.z)})

func _create_citizens()->void:
    var people=[["Murat",Vector3(22,0.9,26),Color(0.78,0.5,0.28),"yardımsever"],["Ayşe",Vector3(-24,0.9,26),Color(0.3,0.68,0.5),"şüpheci"],["Efe",Vector3(22,0.9,-26),Color(0.68,0.4,0.72),"aceleci"],["Selin",Vector3(-24,0.9,-26),Color(0.55,0.45,0.78),"korkak"]]
    for p in people:
        var npc=MeshInstance3D.new()
        var mesh=CapsuleMesh.new()
        mesh.radius=0.34
        mesh.height=1.7
        npc.mesh=mesh
        var mat=StandardMaterial3D.new()
        mat.albedo_color=p[2]
        npc.material_override=mat
        npc.position=p[1]
        game.add_child(npc)
        game.npc_agents.append({"node":npc,"timer":randf_range(2,5),"direction":Vector3.RIGHT,"home":p[1]})
        game.interactables.append({"name":p[0],"kind":"npc","position":Vector3(p[1].x,0,p[1].z)})
        traits[p[0]]=p[3]
        friends[p[0]]=10

func _create_menu()->void:
    var layer=CanvasLayer.new()
    add_child(layer)
    var opener=Button.new()
    opener.text="SİSTEMLER"
    opener.position=Vector2(500,660)
    opener.size=Vector2(150,76)
    layer.add_child(opener)
    opener.pressed.connect(_toggle)
    panel=Panel.new()
    panel.position=Vector2(410,90)
    panel.size=Vector2(460,540)
    panel.visible=false
    layer.add_child(panel)
    var title=Label.new()
    title.text="YENİKENT • YAŞAM / ŞEHİR"
    title.position=Vector2(12,8)
    title.size=Vector2(430,32)
    panel.add_child(title)
    var choices=[["UYU","sleep"],["YEMEK PİŞİR","cook"],["EL YIKA","wash"],["TV İZLE","tv"],["FATURA/ÖDE","bill"],["VERESİYE","credit"],["TAKSİ TAG","taxi"],["OTOBÜS","bus"],["AMBULANS","ambulance"],["İTFAİYE","fire"],["ODAK 5sn","focus"],["TUTUN/TIRMAN","climb"],["SELAM/EMOTE","emote"],["EVİ ÖZELLEŞTİR","decorate"],["KURMACA ŞEHİR OLAYI","event"],["ÇANTA / ENVANTER","inventory"],["İŞLER / GÖREVLER","jobs"],["DÜKKÂN","market"],["ARAÇ GALERİSİ","dealer"],["OTUR","sit"],["KAPAT / DIŞARI","close"]]
    for i in range(choices.size()):
        var b=Button.new()
        b.text=choices[i][0]
        b.position=Vector2(12+(i%2)*218,48+int(i/2)*45)
        b.size=Vector2(208,40)
        panel.add_child(b)
        var action=choices[i][1]
        b.pressed.connect(func():_action(action))

func _toggle()->void:
    panel.visible=not panel.visible
func _say(msg:String)->void:
    if is_instance_valid(game.status_label):game.status_label.text=msg

func handle_interaction(item:Dictionary)->bool:
    var k=String(item.get("kind",""))
    var n=String(item.get("name",""))
    if k=="npc":_dialogue(n);return true
    if k=="home":_enter_home(n);return true
    if k=="clothes":_open_clothing_shop();return true
    if k=="barber":_open_barber();return true
    if k=="food":_buy_food();return true
    if k in ["nuts","phone","pharmacy","hospital","police","firestation","bank","mall","parking","bus","taxi","garage","service_vehicle"]:
        _place(k,n);return true
    return false

func _place(k:String,n:String)->void:
    match k:
        "nuts":_purchase("Kuruyemiş",90,12)
        "phone":_open_accessory_shop()
        "pharmacy":
            illness=maxf(0,illness-35);cold=maxf(0,cold-20)
            _say("Kurgusal bakım ürünü: hastalık/üşüme göstergesi azaltıldı.")
        "hospital":
            illness=0;cold=0;game.energy=minf(100,game.energy+35)
            _say("Hastanede dinlendin; sağlık durumu toparlandı.")
        "police":wanted=0;wanted_left=0;_say("Karakol: kurmaca olay kapandı; aranma seviyesi temizlendi.")
        "firestation":_dispatch("itfaiye",16)
        "bank":_say("Banka simülasyonu: bakiye ₺%d, veresiye borcu ₺%d."%[game.cash,debt])
        "mall":_say("AVM: mağaza ve oturma alanları. Alışveriş akışı prototip.")
        "parking":_open_garage()
        "bus":_ride_bus()
        "taxi":_call_taxi()
        "garage":_open_garage()
        "service_vehicle":_say("Acil servis aracı: kendine özgü siren/ışık profili, dispatch görevi.")
    _refresh_hud()

func _dialogue(n:String)->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text=n+" • KONUŞMA"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    _commerce_button("Selamlaş / sohbet et",52,_social_greet.bind(n))
    _commerce_button("Yol tarifi sor",106,_social_directions.bind(n))
    _commerce_button("Telefonumun şarjı bitti • arama rica et",160,_social_phone.bind(n))
    _commerce_button("Küçük yardım iste",214,_social_help.bind(n))
    _commerce_button("Vedalaş",268,_commerce_close)

func _social_greet(n:String)->void:
    var personality=String(traits.get(n,"meraklı"))
    var score=int(friends.get(n,0))
    var lines=[]
    match personality:
        "yardımsever":lines=["Merhaba! Hoş geldin, nasıl yardımcı olayım?","Mahallede bir şeye ihtiyacın olursa söyle."]
        "kaba":lines=["Şu an konuşmak istemiyorum.","Ne alaka? Başka zaman."]
        "korkak":lines=["Selam. Biraz mesafeli duralım.","Umarım günün iyi geçer."]
        "şüpheci":lines=["Merhaba, ne arıyorsun?","Seni henüz tanımıyorum."]
        "aceleci":lines=["Selam, kısa konuşabiliriz.","Şimdi biraz acelem var."]
        _:lines=["Selam! Yenikent'e hoş geldin.","Bugün mahalle oldukça hareketli."]
    _say("%s (%s • arkadaşlık %d/100): %s"%[n,personality,score,String(lines[randi()%lines.size()])])
    friends[n]=mini(100,score+3)

func _social_directions(n:String)->void:
    var npc_pos:Vector3=Vector3.ZERO
    for item in game.interactables:
        if String(item.get("name",""))==n and String(item.get("kind",""))=="npc":
            npc_pos=item.get("position",Vector3.ZERO)
            break
    # Route is calculated from the NPC's position toward the city square (world origin).
    var dx:float=-npc_pos.x
    var dz:float=-npc_pos.z
    var first:String="kuzeye"
    var second:String="doğuya"
    if absf(dx)>absf(dz):
        first="doğuya" if dx>0 else "batıya"
        second="kuzeye" if dz<0 else "güneye"
    else:
        first="kuzeye" if dz<0 else "güneye"
        second="doğuya" if dx>0 else "batıya"
    var route="Meydana gitmek için önce %s ana cadde boyunca ilerle, sonra %s dön. Tabelaları izlersen meydana ulaşırsın."%[first,second]
    var personality=String(traits.get(n,"meraklı"))
    if personality=="aceleci":_say("%s: Kısaca: %s; hızlıca ana caddeye çık!"%[n,route])
    elif personality=="şüpheci":_say("%s: Tarif verebilirim. %s"%[n,route])
    elif personality=="korkak":_say("%s: Güvenli ana yolu kullan. %s"%[n,route])
    elif personality=="kaba":_say("%s: Ne alaka? Neyse, %s"%[n,route])
    else:_say("%s: %s"%[n,route])

func _social_phone(n:String)->void:
    var personality=String(traits.get(n,"meraklı"))
    if personality=="yardımsever" or int(friends.get(n,0))>=45:
        inventory["telefon_gorusmesi"]=int(inventory.get("telefon_gorusmesi",0))+1
        _say("%s: Şarjın bittiyse kısa bir arama yapabilirsin. Görüşme izni çantana eklendi."%n)
        friends[n]=mini(100,int(friends.get(n,0))+5)
    elif personality=="şüpheci":
        _say("%s: Telefonumun şarjı bitmiş değil; kiminle ve neden arayacaksın? Şimdilik emin değilim."%n)
    elif personality=="korkak":
        _say("%s: Şarjın bitmiş, anlıyorum ama telefonumu paylaşamam. Yakındaki görevliye danış."%n)
    else:
        _say("%s: Kusura bakma, telefonum yanımda değil / şu an paylaşamam."%n)

func _social_help(n:String)->void:
    var score=int(friends.get(n,0))
    if score>=35 and game.cash<250:
        var gift=100
        game.cash+=gift
        friends[n]=maxi(0,score-8)
        _say("%s küçük bir mahalle desteği verdi: +₺%d. Arkadaşlık -8."%[n,gift])
    else:
        _say("%s: Yardım isteği için arkadaşlık seviyesi 35+ ve düşük bakiye koşulu gerekiyor. Şimdiki değer: %d."%[n,score])
    _refresh_hud()

func _buy_food()->void:
    if game.cash>=140:
        game.cash-=140;game.hunger=minf(100,game.hunger+45);game.thirst=minf(100,game.thirst+12)
        _say("Yemek masasına oturup yedin (-₺140).")
    else:_say("Bakiye yetersiz; veresiye menüsünü kullan.")
func _purchase(label:String,cost:int,gain:float)->void:
    if game.cash>=cost:
        game.cash-=cost;game.hunger=minf(100,game.hunger+gain);_say("%s aldın (-₺%d)."%[label,cost])
    else:_say("Bakiye yetersiz; sistemler menüsünde veresiye seç.")
func _change_clothes()->void:
    _open_clothing_shop()

func _open_clothing_shop()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="KIYAFETÇİ • PRESET SEÇ"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    var names=["Mavi günlük","Kırmızı mont","Yeşil kazak","Sarı yağmurluk","Koyu şehir"]
    for i in range(names.size()):
        var idx=i
        _commerce_button(names[i]+" • ₺250",48.0+float(i)*52.0,func():game.change_outfit_to(idx))
    _commerce_button("KAPAT",330,_commerce_close)

func _open_barber()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="BERBER • SAÇ STİLİ"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    var names=["Kısa saç","Dalgalı","Kıvırcık","Tıraşlı"]
    for i in range(names.size()):
        var idx=i
        _commerce_button(names[i]+" • ₺150",48.0+float(i)*58.0,func():_set_hair_style(idx))
    _commerce_button("KAPAT",330,_commerce_close)

func _set_hair_style(index:int)->void:
    if index==game.hair_style_index:
        _say("Bu saç stili zaten seçili.")
        return
    if game.cash<150:
        _say("Berber için ₺150 gerekiyor.")
        return
    game.cash-=150
    game.apply_hair_style(index)
    _say("Saç stili değiştirildi; ₺150 ödendi.")
    _refresh_hud()

func _enter_home(home_id:String="OYUNCU EVİ")->void:
    if inside:
        _exit_home()
        return
    current_home_id=home_id
    room_origin=home_origins.get(home_id,home_origins["OYUNCU EVİ"])
    outside_pos=game.player.global_position
    _build_room()
    game.player.global_position=room_origin+Vector3(0,1,0)
    game.player.velocity=Vector3.ZERO
    inside=true
    _say("%s içindesin. Bu evin genel iç mekân prototipi yüklendi."%home_id)

func _build_room()->void:
    if bool(built_room_ids.get(current_home_id,false)):return
    built_room_ids[current_home_id]=true
    if current_home_id=="OYUNCU EVİ":room_built=true
    game._solid_box(room_origin+Vector3(0,-0.15,0),Vector3(14,0.3,14),Color(0.52,0.42,0.32))
    var wc=Color(0.78,0.72,0.62)
    if current_home_id=="APARTMAN EVİ":wc=Color(0.62,0.68,0.72)
    elif current_home_id=="VİLLA":wc=Color(0.78,0.74,0.62)
    elif current_home_id=="MÜSTAKİL EV":wc=Color(0.72,0.58,0.42)
    elif current_home_id=="KONUT":wc=Color(0.72,0.62,0.58)
    game._solid_box(room_origin+Vector3(0,2.2,-7),Vector3(14,4.4,0.25),wc)
    game._solid_box(room_origin+Vector3(0,2.2,7),Vector3(14,4.4,0.25),wc)
    game._solid_box(room_origin+Vector3(-7,2.2,0),Vector3(0.25,4.4,14),wc)
    game._solid_box(room_origin+Vector3(7,2.2,0),Vector3(0.25,4.4,14),wc)
    game._box(room_origin+Vector3(-3,0.55,-3),Vector3(2.8,1.1,1.4),Color(0.32,0.24,0.18))
    game._box(room_origin+Vector3(3,0.6,-3),Vector3(2,1.2,1.2),Color(0.2,0.28,0.48))
    game._box(room_origin+Vector3(0,0.8,3),Vector3(3,1.6,1.4),Color(0.72,0.68,0.58))
    if current_home_id=="OYUNCU EVİ":
        for i in range(2,home_furniture.size()):
            _spawn_decor(String(home_furniture[i]),i)

func _exit_home()->void:
    if inside:
        game.player.global_position=outside_pos
        game.player.velocity=Vector3.ZERO
        inside=false
        _say("Evden dışarı çıktın.")

func _call_taxi()->void:
    if taxi_arrived:
        _open_taxi_destinations()
    elif taxi_left<=0.0:
        taxi_target=game.player.global_position
        _spawn_taxi()
        taxi_left=12.0
        taxi_arrived=false
        _say("TAG taksisi çağrıldı; araç konumuna doğru geliyor.")
    else:
        _say("Taksi yolda; tahmini kalan %.1f sn."%taxi_left)

func _spawn_taxi()->void:
    if is_instance_valid(taxi_vehicle):taxi_vehicle.queue_free()
    taxi_vehicle=Node3D.new()
    taxi_vehicle.position=Vector3(-42,0.55,-42)
    var body=MeshInstance3D.new()
    var body_mesh=BoxMesh.new()
    body_mesh.size=Vector3(2.0,0.75,3.8)
    body.mesh=body_mesh
    var yellow=StandardMaterial3D.new()
    yellow.albedo_color=Color(0.92,0.72,0.12)
    body.material_override=yellow
    taxi_vehicle.add_child(body)
    var cabin=MeshInstance3D.new()
    var cabin_mesh=BoxMesh.new()
    cabin_mesh.size=Vector3(1.5,0.65,1.8)
    cabin.mesh=cabin_mesh
    cabin.position=Vector3(0,0.72,-0.15)
    var glass=StandardMaterial3D.new()
    glass.albedo_color=Color(0.2,0.3,0.38)
    cabin.material_override=glass
    taxi_vehicle.add_child(cabin)
    var sign=MeshInstance3D.new()
    var sign_mesh=BoxMesh.new()
    sign_mesh.size=Vector3(0.6,0.16,0.3)
    sign.mesh=sign_mesh
    sign.position=Vector3(0,1.12,0)
    sign.material_override=yellow
    taxi_vehicle.add_child(sign)
    game.add_child(taxi_vehicle)

func _open_taxi_destinations()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="TAKSİ • GİDİŞ NOKTASI"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    _commerce_button("Çarşı • ₺100",52,func():_taxi_trip(Vector3(72,1,24),"Çarşı",100))
    _commerce_button("Sahil • ₺150",106,func():_taxi_trip(Vector3(0,1,-96),"Sahil",150))
    _commerce_button("Konut mahallesi • ₺80",160,func():_taxi_trip(Vector3(-72,1,-24),"Konut mahallesi",80))
    _commerce_button("Kapat",214,_commerce_close)

func _taxi_trip(destination:Vector3,label:String,fare:int)->void:
    if game.cash<fare:
        _say("Taksi ücreti ₺%d; bakiye yetersiz."%fare)
        return
    game.cash-=fare
    game.player.global_position=destination
    game.player.velocity=Vector3.ZERO
    taxi_arrived=false
    if is_instance_valid(taxi_vehicle):taxi_vehicle.queue_free()
    commerce_panel.visible=false
    _say("Taksiyle %s noktasına ulaştın. Ücret ₺%d."%[label,fare])
    _refresh_hud()
func _ride_bus()->void:
    _commerce_clear()
    commerce_panel.visible=true
    var title=Label.new()
    title.text="OTOBÜS • HAT SEÇ"
    title.position=Vector2(12,8)
    commerce_panel.add_child(title)
    _commerce_button("Çarşı hattı • ₺35",52,func():_bus_destination(Vector3(72,1,24),"Çarşı"))
    _commerce_button("Sahil hattı • ₺35",106,func():_bus_destination(Vector3(0,1,-96),"Sahil"))
    _commerce_button("Konut hattı • ₺35",160,func():_bus_destination(Vector3(-72,1,-24),"Konut mahallesi"))
    _commerce_button("Kapat",214,_commerce_close)

func _bus_destination(destination:Vector3,line:String)->void:
    if game.cash<35:
        _say("Otobüs bileti ₺35; bakiye yetersiz.")
        return
    game.cash-=35
    game.player.global_position=destination
    game.player.velocity=Vector3.ZERO
    commerce_panel.visible=false
    _say("%s hattına vardın. Bilet -₺35."%line)
    _refresh_hud()
func _dispatch(s:String,t:float)->void:
    var target=Vector3(float(randi_range(-4,4))*24.0,0.0,float(randi_range(-4,4))*24.0)
    var marker_color=Color(0.22,0.38,0.92) if s=="ambulans" else Color(0.92,0.24,0.12)
    var marker=game._box(target+Vector3(0,0.8,0),Vector3(1.0,1.6,1.0),marker_color)
    var station=Vector3(30,0.55,-48) if s=="ambulans" else (Vector3(66,0.55,18) if s=="polis" else Vector3(-66,0.55,18))
    var response_vehicle=_spawn_service_vehicle(s,station)
    events.append({"service":s,"timer":t,"stage":"responding","target":target,"marker":marker,"vehicle":response_vehicle})
    _say("%s çağrısı açıldı. Servis aracı hedef konuma doğru ilerliyor."%s.capitalize())

func _spawn_service_npc(service:String,location:Vector3)->Node3D:
    var responder:=Node3D.new()
    responder.name=service+"_gorevlisi"
    responder.position=location+Vector3(2.2,0,1.4)
    var uniform_color:Color=Color(0.88,0.9,0.94) if service=="ambulans" else (Color(0.12,0.22,0.52) if service=="polis" else Color(0.78,0.16,0.1))
    var torso:=MeshInstance3D.new()
    var torso_mesh:=CapsuleMesh.new()
    torso_mesh.radius=0.34
    torso_mesh.height=1.35
    torso.mesh=torso_mesh
    torso.position.y=0.82
    var uniform:=StandardMaterial3D.new()
    uniform.albedo_color=uniform_color
    torso.material_override=uniform
    responder.add_child(torso)
    var head:=MeshInstance3D.new()
    var head_mesh:=SphereMesh.new()
    head_mesh.radius=0.23
    head_mesh.height=0.46
    head.mesh=head_mesh
    head.position.y=1.65
    var skin:=StandardMaterial3D.new()
    skin.albedo_color=Color(0.72,0.53,0.39)
    head.material_override=skin
    responder.add_child(head)
    var label:=Label3D.new()
    label.text="Doktor" if service=="ambulans" else ("Polis memuru" if service=="polis" else "İtfaiyeci")
    label.position=Vector3(0,2.05,0)
    label.font_size=28
    label.pixel_size=0.008
    responder.add_child(label)
    game.add_child(responder)
    return responder

func _spawn_service_vehicle(service:String,start:Vector3)->Node3D:
    var node=Node3D.new()
    node.position=start
    var body=MeshInstance3D.new()
    var body_mesh=BoxMesh.new()
    body_mesh.size=Vector3(2.1,0.9,4.2)
    body.mesh=body_mesh
    var body_material=StandardMaterial3D.new()
    body_material.albedo_color=Color(0.88,0.88,0.9) if service=="ambulans" else (Color(0.16,0.28,0.68) if service=="polis" else Color(0.78,0.14,0.12))
    body.material_override=body_material
    node.add_child(body)
    var cabin=MeshInstance3D.new()
    var cabin_mesh=BoxMesh.new()
    cabin_mesh.size=Vector3(1.55,0.72,2.0)
    cabin.mesh=cabin_mesh
    cabin.position=Vector3(0,0.78,-0.1)
    var glass=StandardMaterial3D.new()
    glass.albedo_color=Color(0.18,0.28,0.36)
    cabin.material_override=glass
    node.add_child(cabin)
    var lightbar=MeshInstance3D.new()
    var light_mesh=BoxMesh.new()
    light_mesh.size=Vector3(0.9,0.18,0.45)
    lightbar.mesh=light_mesh
    lightbar.position=Vector3(0,1.25,0)
    var light_material=StandardMaterial3D.new()
    light_material.albedo_color=Color(0.12,0.3,0.95) if service in ["ambulans","polis"] else Color(0.95,0.18,0.08)
    light_material.emission_enabled=true
    light_material.emission=light_material.albedo_color
    lightbar.material_override=light_material
    node.add_child(lightbar)
    game.add_child(node)
    return node

func _action(a:String)->void:
    match a:
        "sleep":game.energy=100;game.hunger=maxf(0,game.hunger-4);game.world_time=fmod(game.world_time+8,24);_say("Uyudun: enerji yenilendi, oyun saati ilerledi.")
        "cook":
            if power_cut:_say("Elektrik hizmeti kapalı; yemek pişirmek için faturayı öde.")
            elif game.cash>=65:game.cash-=65;game.hunger=minf(100,game.hunger+38);game.thirst=minf(100,game.thirst+8);electricity+=1;_say("Mutfakta yemek pişirdin (-₺65).")
            else:_say("Malzeme için ₺65 gerekir.")
        "wash":
            if water_cut:_say("Su hizmeti kapalı: faturayı ödeyerek yeniden açabilirsin.")
            else:water+=1;_say("Ellerini yıkadın; su sayacı arttı.")
        "tv":
            if power_cut:_say("Elektrik hizmeti kapalı: faturayı ödeyerek yeniden açabilirsin.")
            else:electricity+=2;game.energy=minf(100,game.energy+4);_say("TV izledin; elektrik tüketimi arttı.")
        "bill":
            if bill<=0:bill=int(120+water*18+electricity*14)
            if game.cash>=bill:
                game.cash-=bill
                _say("Su/elektrik faturası ₺%d ödendi. Hizmetler yeniden açıldı."%bill)
                bill=0;water=0;electricity=0;bill_overdue_time=0.0;power_cut=false;water_cut=false
            else:
                _say("Fatura ₺%d. Gecikmede su/elektrik hizmetleri kısıtlanabilir."%bill)
        "credit":
            if debt<600:
                var amount=mini(200,600-debt);debt+=amount;game.cash+=amount
                _say("₺%d veresiye aldın. Toplam borç ₺%d."%[amount,debt])
            elif game.cash>=debt:game.cash-=debt;debt=0;_say("Veresiye borcunu ödedin; güven yükseldi.")
            else:_say("Veresiye limiti dolu; borç ₺%d."%debt)
        "taxi":_call_taxi()
        "bus":_ride_bus()
        "ambulance":_dispatch("ambulans",12)
        "fire":_dispatch("itfaiye",16)
        "focus":
            if focus_cooldown<=0:focus_left=5;focus_cooldown=15;_say("5 sn odak: etkileşim UI hedef vurgusu (otomatik saldırı yok).")
            else:_say("Odak bekleme: %.1f sn"%focus_cooldown)
        "climb":
            if not game.driving:game.player.velocity.y=5.8;_say("Tutunma/tırmanma kısa hareketi başladı.")
            else:_say("Araçtayken tırmanma kullanılamaz.")
        "sit":
            game.play_emote(5)
            _say("Karakter oturma pozu aldı.")
        "emote":
            var em=["Selamlaşma","Telefonla konuşma","Şaşırma","Yorgunluk","Üzgünlük"]
            var index=randi()%em.size()
            game.play_emote(index)
            _say("%s hareketi oynatılıyor."%em[index])
        "decorate":_open_home_decor()
        "market":_open_market()
        "dealer":_open_car_dealer()
        "inventory":_open_inventory()
        "jobs":_open_jobs()
        "event":
            wanted=mini(5,wanted+1)
            wanted_left=35
            for agent in game.npc_agents:
                agent["panic"]=true
                agent["panic_timer"]=18.0
            _dispatch("polis",12.0)
            _say("Kurmaca güvenlik olayı başladı: aranma %d/5. Polis birimi soyut olay noktasına sevk edildi; yayalar güvenli alana yöneliyor."%wanted)
        "close":
            if inside:_exit_home()
            panel.visible=false
    _refresh_hud()

func tick(delta:float)->void:
    _tick_jobs()
    if wanted_left>0:
        wanted_left-=delta
        if wanted_left<=0:wanted=maxi(0,wanted-1);wanted_left=0;_say("Kurmaca olay kapandı; aranma %d/5."%wanted)
    if taxi_left>0.0:
        taxi_left=maxf(0.0,taxi_left-delta)
        if is_instance_valid(taxi_vehicle):
            var to_target=taxi_target-taxi_vehicle.global_position
            to_target.y=0.0
            if to_target.length()>3.0:
                var travel=to_target.normalized()
                taxi_vehicle.global_position+=travel*delta*18.0
                taxi_vehicle.rotation.y=atan2(-travel.x,-travel.z)
            else:
                taxi_left=0.0
        if taxi_left<=0.0:
            taxi_arrived=true
            _say("TAG taksisi yanına geldi; ETKİLEŞ menüsünden gideceğin hattı seç.")
    focus_left=maxf(0,focus_left-delta);focus_cooldown=maxf(0,focus_cooldown-delta)
    bill_clock+=delta
    if bill_clock>=180:
        bill_clock=0
        bill+=int(100+water*12+electricity*10)
        water=0;electricity=0
        if bill>0:bill_overdue_time=0.0
        _say("Dönem faturası ₺%d oluştu. SİSTEMLER > FATURA/ÖDE."%bill)
    if bill>0:
        bill_overdue_time+=delta
        if bill_overdue_time>=120.0 and not power_cut:
            power_cut=true
            _say("Fatura gecikmesi: elektrik hizmeti oyun içinde kısıtlandı. Ödeme yapınca açılır.")
        if bill_overdue_time>=240.0 and not water_cut:
            water_cut=true
            _say("Fatura uzun süre gecikti: su hizmeti oyun içinde kısıtlandı. Ödeme yapınca açılır.")
    if power_cut:
        game.energy=maxf(0.0,game.energy-delta*0.001)

    for i in range(events.size()-1,-1,-1):
        var event:Dictionary=events[i]
        event.timer=float(event.timer)-delta
        var svc=String(event.service)
        if String(event.stage)=="responding":
            var response_vehicle=event.get("vehicle") as Node3D
            var target:Vector3=event.target
            if is_instance_valid(response_vehicle):
                var travel=target-response_vehicle.global_position
                travel.y=0.0
                if travel.length()>4.0:
                    var direction=travel.normalized()
                    response_vehicle.global_position+=direction*delta*18.0
                    response_vehicle.rotation.y=atan2(-direction.x,-direction.z)
                else:
                    event.timer=0.0
            if event.timer<=0.0:
                event.stage="on_scene"
                event.timer=14.0
                var responder:Node3D=_spawn_service_npc(svc,target)
                event["responder"]=responder
                _say("%s aracı olay alanına ulaştı; görevli NPC sahaya indi."%svc.capitalize())
        elif event.timer<=0.0:
            if is_instance_valid(event.marker):event.marker.queue_free()
            var finished_vehicle=event.get("vehicle") as Node3D
            if is_instance_valid(finished_vehicle):finished_vehicle.queue_free()
            var finished_responder=event.get("responder") as Node3D
            if is_instance_valid(finished_responder):finished_responder.queue_free()
            events.remove_at(i)
            _say("%s görevi kapandı; görevli birim istasyona döndü."%svc.capitalize())
    if game.weather_rain:cold=minf(100,cold+delta*0.02)
    else:cold=maxf(0,cold-delta*0.01)
    if cold>60:illness=minf(100,illness+delta*0.01);game.player_speed=4.2 if not game.running else 6.5
    if illness>0:game.energy=maxf(0,game.energy-delta*0.002)

func hud_suffix()->String:
    return "Aranma %d/5 • Borç ₺%d • Fatura ₺%d • Hizmet: %s/%s • Üşüme %d%% • Arkadaşlık %d"%[wanted,debt,bill,("KAPALI" if power_cut else "AÇIK"),("KAPALI" if water_cut else "AÇIK"),int(cold),int(friends.get("Murat",0))]
func save_to_config(cfg:ConfigFile)->void:
    cfg.set_value("systems","schema_version",2)
    cfg.set_value("systems","debt",maxi(0,debt))
    cfg.set_value("systems","friends",friends)
    cfg.set_value("systems","wanted",clampi(wanted,0,5))
    cfg.set_value("systems","bill",maxi(0,bill))
    cfg.set_value("systems","bill_overdue_time",maxf(0.0,bill_overdue_time))
    cfg.set_value("systems","power_cut",power_cut)
    cfg.set_value("systems","water_cut",water_cut)
    cfg.set_value("systems","water",maxf(0.0,water))
    cfg.set_value("systems","electricity",maxf(0.0,electricity))
    cfg.set_value("systems","cold",clampf(cold,0.0,100.0))
    cfg.set_value("systems","illness",clampf(illness,0.0,100.0))
    cfg.set_value("systems","inventory",inventory)
    cfg.set_value("systems","job_progress",job_progress)
    cfg.set_value("systems","active_job",active_job)
    cfg.set_value("systems","job_target",job_target)
    cfg.set_value("systems","owned_cars",owned_cars)
    cfg.set_value("systems","home_furniture",home_furniture)
    cfg.set_value("systems","vehicle_stored",vehicle_stored)
    cfg.set_value("systems","inside_home",inside)
    cfg.set_value("systems","outside_pos",outside_pos)
    cfg.set_value("systems","current_home_id",current_home_id)
    cfg.set_value("systems","built_room_ids",built_room_ids)

func load_from_config(cfg:ConfigFile)->void:
    var schema_version:int=int(cfg.get_value("systems","schema_version",1))
    # Version 1 saves predate the schema marker; defaults below migrate them safely.
    debt=maxi(0,int(cfg.get_value("systems","debt",debt)))
    friends=cfg.get_value("systems","friends",friends)
    wanted=clampi(int(cfg.get_value("systems","wanted",wanted)),0,5)
    bill=maxi(0,int(cfg.get_value("systems","bill",bill)))
    bill_overdue_time=maxf(0.0,float(cfg.get_value("systems","bill_overdue_time",bill_overdue_time)))
    power_cut=bool(cfg.get_value("systems","power_cut",power_cut))
    water_cut=bool(cfg.get_value("systems","water_cut",water_cut))
    water=maxf(0.0,float(cfg.get_value("systems","water",water)))
    electricity=maxf(0.0,float(cfg.get_value("systems","electricity",electricity)))
    cold=clampf(float(cfg.get_value("systems","cold",cold)),0.0,100.0)
    illness=clampf(float(cfg.get_value("systems","illness",illness)),0.0,100.0)
    inventory=cfg.get_value("systems","inventory",inventory)
    job_progress=cfg.get_value("systems","job_progress",job_progress)
    active_job=String(cfg.get_value("systems","active_job",active_job))
    job_target=cfg.get_value("systems","job_target",job_target)
    owned_cars=cfg.get_value("systems","owned_cars",owned_cars)
    home_furniture=cfg.get_value("systems","home_furniture",home_furniture)
    vehicle_stored=bool(cfg.get_value("systems","vehicle_stored",vehicle_stored))
    inside=bool(cfg.get_value("systems","inside_home",inside))
    outside_pos=cfg.get_value("systems","outside_pos",outside_pos)
    current_home_id=String(cfg.get_value("systems","current_home_id",current_home_id))
    if not home_origins.has(current_home_id):
        current_home_id="OYUNCU EVİ"
    built_room_ids=cfg.get_value("systems","built_room_ids",built_room_ids)
    room_origin=home_origins.get(current_home_id,home_origins["OYUNCU EVİ"])
    room_built=bool(built_room_ids.get("OYUNCU EVİ",false))
    # Unknown newer schema versions retain known fields and use safe defaults.
    if inside:
        _build_room()
func _refresh_hud()->void:
    game._update_hud()

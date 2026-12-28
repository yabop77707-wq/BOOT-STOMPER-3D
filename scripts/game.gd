extends Node3D

const CAR_COUNT := 18
var player: Node3D
var cars: Array[Node3D] = []
var score := 0
var move_vector := Vector2.ZERO
var stomp_requested := false
var hud: Label
var score_label: Label
var hint: Label
var camera_pivot: Node3D

func _ready() -> void:
	randomize()
	_make_world()
	_make_player()
	_make_cars()
	_make_ui()
	Input.mouse_mode = Input.MOUSE_MODE_CAPTURED

func _make_mat(color: Color, rough := 0.85) -> StandardMaterial3D:
	var m := StandardMaterial3D.new()
	m.albedo_color = color
	m.roughness = rough
	return m

func _box(parent: Node3D, size: Vector3, pos: Vector3, mat: Material) -> MeshInstance3D:
	var n := MeshInstance3D.new()
	var mesh := BoxMesh.new()
	mesh.size = size
	n.mesh = mesh
	n.position = pos
	n.material_override = mat
	parent.add_child(n)
	return n

func _make_world() -> void:
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-48, -30, 0)
	sun.light_energy = 1.25
	add_child(sun)
	var env := WorldEnvironment.new()
	var e := Environment.new()
	e.background_mode = Environment.BG_SKY
	e.sky = Sky.new()
	e.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	e.ambient_light_color = Color(0.55, 0.58, 0.62)
	e.ambient_light_energy = 0.7
	env.environment = e
	add_child(env)
	var ground := _box(self, Vector3(90, 1, 90), Vector3(0, -0.55, 0), _make_mat(Color(0.28, 0.31, 0.25)))
	for i in range(32):
		var junk := _box(self, Vector3(randf_range(0.4, 1.4), randf_range(0.3, 1.2), randf_range(0.4, 1.4)), Vector3(randf_range(-40,40), 0.1, randf_range(-40,40)), _make_mat(Color(0.25,0.24,0.2)))
		junk.rotation.y = randf() * TAU

func _make_player() -> void:
	player = Node3D.new()
	player.name = "GiantFurry"
	add_child(player)
	var fur := _make_mat(Color(0.42, 0.22, 0.12))
	var belly := _make_mat(Color(0.72, 0.48, 0.32))
	var boot := _make_mat(Color(0.08, 0.22, 0.18), 0.35)
	var black := _make_mat(Color(0.025,0.02,0.02),0.2)
	var body := MeshInstance3D.new()
	var cap := CapsuleMesh.new()
	cap.radius = 1.05
	cap.height = 3.2
	body.mesh = cap
	body.position.y = 2.45
	body.material_override = fur
	player.add_child(body)
	var head := MeshInstance3D.new()
	var sm := SphereMesh.new()
	sm.radius = 1.05
	sm.height = 2.0
	head.mesh = sm
	head.position = Vector3(0,4.35,0.15)
	head.material_override = fur
	player.add_child(head)
	var muzzle := MeshInstance3D.new()
	var muzzle_mesh := SphereMesh.new()
	muzzle_mesh.radius = 0.48
	muzzle_mesh.height = 0.65
	muzzle.mesh = muzzle_mesh
	muzzle.position = Vector3(0,4.0,-0.75)
	muzzle.material_override = belly
	player.add_child(muzzle)
	for x in [-0.38,0.38]:
		var eye := MeshInstance3D.new()
		var eye_mesh := SphereMesh.new()
		eye_mesh.radius = 0.13
		eye.mesh = eye_mesh
		eye.position = Vector3(x,4.55,-0.78)
		eye.material_override = black
		player.add_child(eye)
	for x in [-0.72,0.72]:
		var ear := MeshInstance3D.new()
		var ear_mesh := SphereMesh.new()
		ear_mesh.radius = 0.42
		ear_mesh.height = 0.85
		ear.mesh = ear_mesh
		ear.position = Vector3(x,5.1,0.18)
		ear.material_override = fur
		player.add_child(ear)
		var leg := _box(player, Vector3(0.65,1.25,0.7), Vector3(x*0.68,0.72,0), fur)
		var shaft := _box(player, Vector3(0.82,1.0,0.88), Vector3(x*0.68,0.5,-0.08), boot)
		var toe := _box(player, Vector3(1.05,0.45,1.5), Vector3(x*0.68,0.22,-0.62), boot)
		var sole := _box(player, Vector3(1.08,0.13,1.52), Vector3(x*0.68,-0.02,-0.62), black)
	var cam := Camera3D.new()
	cam.position = Vector3(0, 7.5, 13)
	cam.rotation_degrees = Vector3(-22,0,0)
	player.add_child(cam)
	cam.current = true

func _make_cars() -> void:
	var paints := [Color(0.55,0.12,0.08),Color(0.12,0.25,0.48),Color(0.62,0.55,0.18),Color(0.2,0.32,0.22),Color(0.45,0.43,0.4)]
	for i in range(CAR_COUNT):
		var car := Node3D.new()
		car.position = Vector3(randf_range(-32,32),0,randf_range(-32,32))
		if car.position.length() < 9: car.position.x += 14
		add_child(car)
		car.set_meta("crushed", false)
		var paint := _make_mat(paints[i % paints.size()],0.4)
		_box(car,Vector3(4.0,1.1,2.0),Vector3(0,0.85,0),paint)
		_box(car,Vector3(2.2,0.85,1.8),Vector3(-0.15,1.75,0),paint)
		var glass := _make_mat(Color(0.12,0.2,0.23,0.8),0.25)
		_box(car,Vector3(1.85,0.58,1.83),Vector3(-0.15,1.78,0),glass)
		var tire := _make_mat(Color(0.025,0.025,0.025))
		for x in [-1.25,1.25]:
			for z in [-1.0,1.0]:
				var w := MeshInstance3D.new()
				var cyl := CylinderMesh.new()
				cyl.top_radius = 0.42
				cyl.bottom_radius = 0.42
				cyl.height = 0.25
				w.mesh = cyl
				w.position = Vector3(x,0.45,z)
				w.rotation_degrees.z = 90
				w.material_override = tire
				car.add_child(w)
		cars.append(car)

func _make_ui() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	score_label = Label.new()
	score_label.position = Vector2(24,18)
	score_label.add_theme_font_size_override("font_size",30)
	score_label.text = "CARS CRUSHED: 0"
	layer.add_child(score_label)
	hint = Label.new()
	hint.position = Vector2(24,58)
	hint.text = "WASD / arrows: move    SPACE: STOMP    Mobile: buttons"
	layer.add_child(hint)
	var jump := Button.new()
	jump.text = "STOMP!"
	jump.position = Vector2(1040,570)
	jump.size = Vector2(190,100)
	jump.add_theme_font_size_override("font_size",28)
	jump.pressed.connect(_stomp)
	layer.add_child(jump)
	var up := Button.new()
	up.text = "▲"
	up.position = Vector2(100,560)
	up.size = Vector2(90,80)
	layer.add_child(up)
	up.button_down.connect(func(): move_vector.y = -1)
	up.button_up.connect(func(): move_vector.y = 0)
	var left := Button.new()
	left.text = "◀"
	left.position = Vector2(10,640)
	left.size = Vector2(90,70)
	layer.add_child(left)
	left.button_down.connect(func(): move_vector.x = -1)
	left.button_up.connect(func(): move_vector.x = 0)
	var right := Button.new()
	right.text = "▶"
	right.position = Vector2(190,640)
	right.size = Vector2(90,70)
	layer.add_child(right)
	right.button_down.connect(func(): move_vector.x = 1)
	right.button_up.connect(func(): move_vector.x = 0)
	var down := Button.new()
	down.text = "▼"
	down.position = Vector2(100,650)
	down.size = Vector2(90,70)
	layer.add_child(down)
	down.button_down.connect(func(): move_vector.y = 1)
	down.button_up.connect(func(): move_vector.y = 0)

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventKey and event.pressed and event.keycode == KEY_SPACE:
		_stomp()
	if event is InputEventMouseButton and event.pressed:
		Input.mouse_mode = Input.MOUSE_MODE_CAPTURED

func _process(delta: float) -> void:
	var keyboard := Input.get_vector("ui_left","ui_right","ui_up","ui_down")
	var direction := keyboard
	if move_vector.length() > 0.1: direction = move_vector
	var v := Vector3(direction.x,0,direction.y)
	if v.length() > 0.1:
		player.position += v.normalized() * 10.0 * delta
		player.rotation.y = lerp_angle(player.rotation.y, atan2(-v.x,-v.z), delta*8.0)
	player.position.x = clamp(player.position.x,-42,42)
	player.position.z = clamp(player.position.z,-42,42)

func _stomp() -> void:
	var hit := false
	for car in cars:
		if not is_instance_valid(car) or car.get_meta("crushed"): continue
		var d := Vector2(car.position.x-player.position.x,car.position.z-player.position.z).length()
		if d < 4.5:
			car.set_meta("crushed",true)
			var tween := create_tween()
			tween.tween_property(car,"scale:y",0.24,0.22)
			tween.parallel().tween_property(car,"position:y",-0.25,0.22)
			tween.tween_property(car,"rotation:z",randf_range(-0.08,0.08),0.12)
			score += 1
			hit = true
	score_label.text = "CARS CRUSHED: %d" % score
	if hit:
		hint.text = "CRUNCH! Nice stomp!"
	else:
		hint.text = "Get closer to a car, then STOMP!"

## Entry point:
##   Godot --path tools/godot/project --resolution 320x240 --script res://render.gd -- <meshes_dir> <out_dir>
## Renders obj_<id>.png (album, levels) and theme_<id>.png (store cards).
extends SceneTree

const Studio = preload("res://studio.gd")

func _initialize() -> void:
	_run.call_deferred()

func _model(mesh: ArrayMesh, mat: Material, turn: float) -> Node3D:
	var root := Node3D.new()
	var mi := MeshInstance3D.new()
	mi.mesh = mesh
	mi.material_override = mat
	# fit about 1 unit: the game objects are roughly 1 to 1.4 across
	var aabb := mesh.get_aabb()
	var s: float = 1.55 / max(aabb.size.x, max(aabb.size.y, aabb.size.z))
	mi.scale = Vector3.ONE * s
	mi.position = -aabb.get_center() * s
	root.add_child(mi)
	root.rotation = Vector3(0.0, turn, 0.0)
	return root

func _run() -> void:
	var args := OS.get_cmdline_user_args()
	var meshes: String = args[0]
	var out_dir: String = args[1]
	var st := Studio.new(self, out_dir)
	var t0 := Time.get_ticks_msec()
	var ids := []
	for line in FileAccess.get_file_as_string(meshes.path_join("objects.txt")).split("\n", false):
		ids.append(line.split(" ")[0])
	# album and level art: each object, painted, on a transparent background
	for id in ids:
		var mesh := Studio.load_obj(meshes.path_join(id + ".obj"))
		var model := _model(mesh, Studio.material(0.35, Color(1, 1, 1)), -0.35)
		await st.render(model, "obj_" + id, Vector2i(320, 320), Color(0.6, 0.8, 1.0), Color(1, 0.97, 0.92), true)
	await st.flush()
	# store cards: a hero object in each theme's colours and sky
	var themes = JSON.parse_string(FileAccess.get_file_as_string(meshes.path_join("themes.json")))
	var heroes := ["cube", "duck", "planet", "pumpkin", "sphere", "star", "cat", "cupcake", "moon", "gem", "drum", "crown"]
	var i := 0
	for t in themes:
		var hero: String = heroes[i % heroes.size()]
		var mesh := Studio.load_obj(meshes.path_join(hero + ".obj"))
		var tint := Color.html(t["base"])
		var model := _model(mesh, Studio.material(float(t["gloss"]), tint), -0.5)
		await st.render(model, "theme_" + t["id"], Vector2i(480, 420), Color.html(t["skyTop"]), Color.html(t["skyBottom"]), false, 3.7, Color.html(t["light"]))
		i += 1
	# "auto": a sampler of worlds
	var auto_mesh := Studio.load_obj(meshes.path_join("planet.obj"))
	await st.render(_model(auto_mesh, Studio.material(0.4), -0.4), "theme_auto", Vector2i(480, 420), Color(0.49, 0.78, 0.95), Color(1.0, 0.86, 0.5), false, 3.7)
	await st.flush()
	print("DONE in ", Time.get_ticks_msec() - t0, " ms")
	quit()

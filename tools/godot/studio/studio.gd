## Paper Clash 2 art studio: renders the game's real 3D objects (OBJ meshes exported by
## ExportArtTest) into store and album art. Everything is built in code.
extends RefCounted

var tree: SceneTree
var out_root: String
var queue: Array = []

func _init(t: SceneTree, out_dir: String) -> void:
	tree = t
	out_root = out_dir

## Reads an OBJ with "v x y z r g b", "vn" and "f a//a b//b c//c" lines into a mesh.
static func load_obj(path: String) -> ArrayMesh:
	var f := FileAccess.open(path, FileAccess.READ)
	var verts := PackedVector3Array()
	var cols := PackedColorArray()
	var norms := PackedVector3Array()
	var st := SurfaceTool.new()
	st.begin(Mesh.PRIMITIVE_TRIANGLES)
	var faces := []
	while not f.eof_reached():
		var line := f.get_line()
		if line.begins_with("v "):
			var p := line.split(" ", false)
			verts.append(Vector3(p[1].to_float(), p[2].to_float(), p[3].to_float()))
			cols.append(Color(p[4].to_float(), p[5].to_float(), p[6].to_float()) if p.size() >= 7 else Color.WHITE)
		elif line.begins_with("vn "):
			var p := line.split(" ", false)
			norms.append(Vector3(p[1].to_float(), p[2].to_float(), p[3].to_float()))
		elif line.begins_with("f "):
			var p := line.split(" ", false)
			faces.append([p[1].split("/")[0].to_int() - 1, p[2].split("/")[0].to_int() - 1, p[3].split("/")[0].to_int() - 1])
	for tri in faces:
		# Godot's front faces wind clockwise: emit a, c, b
		for k in [0, 2, 1]:
			var i: int = tri[k]
			st.set_color(cols[i])
			st.set_normal(norms[i])
			st.add_vertex(verts[i])
	return st.commit()

static func material(gloss: float, tint := Color.WHITE) -> StandardMaterial3D:
	var m := StandardMaterial3D.new()
	m.vertex_color_use_as_albedo = true
	m.albedo_color = tint
	m.roughness = lerp(0.75, 0.22, gloss)
	m.metallic = 0.0
	m.rim_enabled = true
	m.rim = 0.25
	m.rim_tint = 0.6
	m.clearcoat_enabled = gloss > 0.5
	m.clearcoat = gloss * 0.6
	m.cull_mode = BaseMaterial3D.CULL_DISABLED
	return m

## Queues one render; flush() renders the queued ones in parallel (one viewport each).
func render(model: Node3D, name: String, size: Vector2i, sky_top: Color, sky_bottom: Color, transparent: bool, dist := 3.4, light := Color(1.0, 0.97, 0.9)) -> void:
	queue.append([model, name, size, sky_top, sky_bottom, transparent, dist, light])
	if queue.size() >= 16:
		await flush()

func flush() -> void:
	if queue.is_empty(): return
	var jobs := queue.duplicate()
	queue.clear()
	var vps := []
	for j in jobs:
		vps.append(_setup(j))
	for i in range(6):
		await tree.process_frame
	await RenderingServer.frame_post_draw
	for k in range(jobs.size()):
		var img: Image = vps[k].get_texture().get_image()
		DirAccess.make_dir_recursive_absolute(out_root)
		img.save_png(out_root.path_join(jobs[k][1] + ".png"))
		vps[k].queue_free()
	await tree.process_frame

func _setup(j: Array) -> SubViewport:
	var model: Node3D = j[0]
	var size: Vector2i = j[2]
	var top: Color = j[3]
	var bottom: Color = j[4]
	var transparent: bool = j[5]
	var dist: float = j[6]
	var light_col: Color = j[7]
	var vp := SubViewport.new()
	vp.size = size
	vp.transparent_bg = transparent
	vp.own_world_3d = true
	vp.msaa_3d = Viewport.MSAA_8X
	vp.render_target_update_mode = SubViewport.UPDATE_ALWAYS
	tree.root.add_child(vp)

	var env := Environment.new()
	var sky_mat := ProceduralSkyMaterial.new()
	sky_mat.sky_top_color = top
	sky_mat.sky_horizon_color = bottom
	sky_mat.ground_horizon_color = bottom
	sky_mat.ground_bottom_color = bottom.darkened(0.15)
	sky_mat.sun_angle_max = 0.0
	var sky := Sky.new()
	sky.sky_material = sky_mat
	env.sky = sky
	env.background_mode = Environment.BG_CLEAR_COLOR if transparent else Environment.BG_SKY
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = top.lerp(Color.WHITE, 0.55)
	env.ambient_light_energy = 0.55
	env.reflected_light_source = Environment.REFLECTION_SOURCE_SKY
	env.tonemap_mode = Environment.TONE_MAPPER_LINEAR
	env.ssao_enabled = true
	env.ssao_intensity = 1.2
	var we := WorldEnvironment.new()
	we.environment = env
	vp.add_child(we)

	var cam := Camera3D.new()
	cam.fov = 32.0
	var cpos := Vector3(0.0, 0.75, 2.6).normalized() * dist
	cam.transform = Transform3D(Basis.looking_at(-cpos.normalized(), Vector3.UP), cpos)
	vp.add_child(cam)

	var key := DirectionalLight3D.new()
	key.light_energy = 1.15
	key.light_color = light_col
	key.shadow_enabled = true
	key.shadow_blur = 2.5
	key.transform = Transform3D(Basis.looking_at(Vector3(0.55, -0.8, -0.6).normalized(), Vector3.UP), Vector3.ZERO)
	vp.add_child(key)
	var fill := DirectionalLight3D.new()
	fill.light_energy = 0.35
	fill.light_color = Color(0.8, 0.88, 1.0)
	fill.transform = Transform3D(Basis.looking_at(Vector3(-0.8, -0.2, -0.5).normalized(), Vector3.UP), Vector3.ZERO)
	vp.add_child(fill)
	var rim := DirectionalLight3D.new()
	rim.light_energy = 0.6
	rim.transform = Transform3D(Basis.looking_at(Vector3(0.1, -0.3, 1.0).normalized(), Vector3.UP), Vector3.ZERO)
	vp.add_child(rim)
	vp.add_child(model)
	return vp

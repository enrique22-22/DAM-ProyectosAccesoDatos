package interfaz;

public class PlantillasExamen {

	public static void main(String[] args) {

		// =====================================================================
		// A. ALTA SIMPLE + RESOLVER FK POR NOMBRE (Insertar_Departamento / b1)
		// =====================================================================
		/*
		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);
		try {
			System.out.print("Nombre del departamento: ");
			String nombreDept = sc.nextLine().trim();
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();
			// Si hay que convertir nombre -> ID FK (b1):
			// Integer idDept = new DaoDepartamento().buscarIdPorNombre(nombreDept);
			// if (idDept == null) { System.out.println("Departamento no encontrado."); return; }
			// Si es alta directa con AUTO_INCREMENT:
			Departamento d = new Departamento(null, nombreDept);
			new DaoDepartamento().grabar(d);
			System.out.println("Guardado con ID: " + d.getIddepartamento());
		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) conJdbc.desconectar();
			sc.close();
		}
		*/

		// =====================================================================
		// B. LOGIN (ejer 5.2 - ejer52_testValidarUsuario)
		// =====================================================================
		/*
		Boolean ok = new DaoUsuario().testUsuario(user, pass);
		System.out.println(ok ? "Usuario correcto" : "Usuario incorrecto");
		*/

		// =====================================================================
		// C. CONSULTA RAMIFICADA POR ID (ejer 5.3 - exer53_Dept_Grupo)
		// =====================================================================
		/*
		String nombreDG = new DaoUsuario().buscarDeptOGrupo(idUsuario);
		if (nombreDG != null) System.out.println("El usuario pertenece a " + nombreDG);
		*/

		// =====================================================================
		// D. ESTADOS, BAJA LÓGICA Y MASIVA (b2, b3, b4)
		// =====================================================================
		/*
		// b2:
		new DaoArticulo().actualizarEstado(idArt, nuevoEstado);
		// b3 (curdate() en SQL):
		new DaoArticulo().darDeBaja(idArt, idUsuarioBaja);
		// b4 (masiva):
		int total = new DaoArticulo().retirarConFechaBaja();
		System.out.println("Artículos actualizados a retirado: " + total);
		*/

		// =====================================================================
		// E. PRÉSTAMO EN 2 PASOS (c1 - exerc1)
		// =====================================================================
		/*
		Usuario usr = dusu.buscarPorId(idusu);
		Articulo art = dart.buscarPorId(idart);
		if (usr == null || art == null) {
			System.out.println("El usuario o el artículo no existe.");
		} else if (ds.puedePrestar(idusu, idart)) {
			Salida s = new Salida(null, idusu, idart, LocalDateTime.now(), null);
			ds.grabar(s);
			System.out.println("Préstamo realizado: " + s);
		} else {
			System.out.println("El usuario ya tiene préstamo o el artículo no se puede prestar.");
		}
		*/

		// =====================================================================
		// F. DEVOLUCIÓN VALIDANDO 0–30 DÍAS (c2 - exerc2)
		// =====================================================================
		/*
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		LocalDateTime fsalida = LocalDateTime.parse(txtSalida.trim(), fmt);
		LocalDateTime fdevolucion = LocalDateTime.parse(txtDev.trim(), fmt);
		if (fsalida.isAfter(fdevolucion)) {
			System.out.println("La devolución no puede ser anterior a la salida.");
		} else if (fdevolucion.isAfter(fsalida.plusDays(30))) {
			System.out.println("La devolución no puede superar los 30 días.");
		} else {
			ds.actualiza_fecha(new Salida(null, idusu, idart, fsalida, fdevolucion));
			System.out.println("Devolución actualizada.");
		}
		// (Capturar DateTimeParseException y BusinessException)
		*/

		// =====================================================================
		// G. FILTROS OPCIONALES d1 (List<POJO>) Y d2 (LocalDate / java.sql.Date)
		// =====================================================================
		/*
		try {
			System.out.print("Departamento (Enter = todos): ");
			String dTxt = sc.nextLine().trim();
			Integer dept = dTxt.isEmpty() ? null : Integer.valueOf(dTxt);

			System.out.print("Fecha yyyy-MM-dd (Enter = todas): ");
			String fTxt = sc.nextLine().trim();
			// Opción recomendada (LocalDate):
			LocalDate fecha = fTxt.isEmpty() ? null : LocalDate.parse(fTxt, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
			// Atajo de la profe (exige yyyy-MM-dd y lanza IllegalArgumentException):
			// java.sql.Date fecha = fTxt.isEmpty() ? null : java.sql.Date.valueOf(fTxt);

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();

			// Con List<String>:
			List<String> res = new DaoArticulo().informeD2(dept, fecha);
			if (res.isEmpty()) System.out.println("Sin resultados.");
			for (String linea : res) System.out.println(linea);

			// Con List<POJO> parcial (d1):
			// List<Articulo> res = new DaoArticulo().listar_filtro_art(dept, espacio);
			// for (Articulo a : res) System.out.println(a.getIdArticulo() + " | " + a.getNumserie() + " | " + a.getEstado());

			// Si te obligan a List<Object[]>:
			// List<Object[]> res = new DaoArticulo().listar_filtro_dept_fecha(dept, fecha);
			// for (Object[] f : res) System.out.println(f[0] + " | " + f[1] + " | " + f[2]);
		} catch (NumberFormatException e) {
			System.out.println("El departamento debe ser un número entero.");
		} catch (DateTimeParseException e) { // o IllegalArgumentException si usas java.sql.Date.valueOf
			System.out.println("Formato de fecha incorrecto (yyyy-MM-dd).");
		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) conJdbc.desconectar();
			sc.close();
		}
		*/

		// =====================================================================
		// H. INFORME SIN FILTROS (d3 - exerd3)
		// =====================================================================
		/*
		List<String> lista = new DaoArticulo().cont_articulos();
		if (lista.isEmpty()) System.out.println("Sin resultados.");
		for (String linea : lista) System.out.println(linea);
		// (Si fuera List<Object[]>: for (Object[] f : lista) System.out.println(f[0] + " | " + f[1] + " | " + f[2]);)
		*/

		// =====================================================================
		// I. RANGO ENTRE DOS FECHAS (d4 - exerd4)
		// =====================================================================
		/*
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		System.out.print("Desde (yyyy-MM-dd HH:mm:ss): ");
		LocalDateTime desde = LocalDateTime.parse(sc.nextLine().trim(), fmt);
		System.out.print("Hasta (yyyy-MM-dd HH:mm:ss): ");
		LocalDateTime hasta = LocalDateTime.parse(sc.nextLine().trim(), fmt);
		if (desde.isAfter(hasta)) {
			System.out.println("La fecha inicial no puede ser posterior a la final.");
			return;
		}
		List<String> lista = new DaoSalida().buscar_fechas(desde, hasta);
		if (lista.isEmpty()) System.out.println("No hay préstamos entre esas fechas.");
		for (String linea : lista) System.out.println(linea);
		*/

		// =====================================================================
		// J. LECTURA DE FECHA SI EN EL POJO USAS java.util.Date (estilo antiguo)
		// =====================================================================
		/*
		// Imports: java.text.ParseException, java.text.SimpleDateFormat, java.util.Date
		SimpleDateFormat sf = new SimpleDateFormat("dd/MM/yyyy");
		sf.setLenient(false); // Evita fechas falsas como 32/01/2026
		try {
			Date fecha = fechaTxt.isEmpty() ? new Date() : sf.parse(fechaTxt);
		} catch (ParseException e) { // Obligatorio capturarla
			System.out.println("Formato incorrecto (dd/MM/yyyy).");
			return;
		}
		*/
	}
}

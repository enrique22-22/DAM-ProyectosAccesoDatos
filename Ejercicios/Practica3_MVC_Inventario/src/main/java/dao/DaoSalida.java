package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import pojos.Articulo;
import pojos.Rol;
import pojos.Salida;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class DaoSalida extends DaoGenerico<Salida, Integer> {

	@Override
	public void grabar(Salida s) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			// Preparar para la insercion
			String sql = "INSERT INTO salida " + "(usuario,articulo,fechasalida) " + "VALUES (?,?,?)";

			pstm = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
			pstm.setInt(1, s.getUsuario());
			pstm.setInt(2, s.getArticulo());
			pstm.setTimestamp(3, java.sql.Timestamp.valueOf(s.getFechaSalida()));
			// La fecha de devoluci�n se actualiza al devolvel el art�culo
			/* pstm.setTimestamp(4,java.sql.Timestamp.valueOf(o.getFechaDevolucion())); */

			// insertar
			pstm.executeUpdate();

			// obtener clave generada
			rs = pstm.getGeneratedKeys();
			if (rs.first()) {
				Integer id = rs.getInt(1);
				s.setIdSalida(id);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Salida o) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			// Preparar la actualizacion.
			String sql = "UPDATE salida" + " SET  usuario = ?, articulo = ? , fechasalida = ? , fechadevolucion = ? "
					+ " WHERE idsalida = ?";

			pstm = con.prepareStatement(sql);
			pstm.setInt(1, o.getUsuario());
			pstm.setInt(2, o.getArticulo());
			pstm.setTimestamp(3, java.sql.Timestamp.valueOf(o.getFechaSalida()));
			pstm.setTimestamp(4, java.sql.Timestamp.valueOf(o.getFechaDevolucion()));
			pstm.setInt(5, o.getIdSalida());

			// Ejecutar la actualizacion
			int actualizados = pstm.executeUpdate();
			if (actualizados == 0)
				throw new BusinessException("La salida a modificar no existe");

		} catch (SQLException e) {
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}

	}

	@Override
	public List<Salida> buscarTodos() throws BusinessException {
		List<Salida> result = new ArrayList<Salida>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM salida";
			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				Salida s = new Salida();
				s.setIdSalida(rs.getInt(1));
				s.setUsuario(rs.getInt(2));
				LocalDateTime fechaSal = rs.getTimestamp("fechaSalida").toLocalDateTime();
				s.setFechaSalida(fechaSal);

				result.add(s);
			}
			return result;

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	// METODOS DE GESTION ------------------------------
	public Boolean grabar_prestamos(Salida s) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Integer cont = 0;
		String sql = null;
		Boolean estado = false;
		try {
			// Comprobamos que el usuario no tiene artículos prestados
			sql = "select * from salida where usuario=? and fechadevolucion is null";
			pstm = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
			pstm.setInt(1, s.getUsuario());

			rs = pstm.executeQuery();
			/*
			 * encontramos una fila en el que el usaruio tiene un artículo pendiente de
			 * devoluacion
			 */
			if (rs.first()) { // no podemos realizar el préstamo
				estado = false;
			} else {// comprogar si se puede prestar el artículo articulo,operativo, no esté prestad
				sql = "select * from articulo a left join salida s " + "on a.idarticulo=s.articulo"
						+ " where (a.idarticulo=? and estado in('retirado','mantenimiento')) or "
						+ " (s.articulo=? and fechadevolucion is null)";
				pstm = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
				pstm.setInt(1, s.getArticulo());
				pstm.setInt(2, s.getArticulo());
				rs = pstm.executeQuery();
				// encontramos una fila que devuelva en esa select
				// el artículo no se puede prestar
				if (rs.first()) { // no podemos realizar el préstamo
					estado = false;
				} else
					estado = true;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al prestar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		return estado;

	}

	public void actualiza_fecha(Salida s) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		String sql = null;
		ResultSet rs = null;
		try {
			sql = "select idsalida from salida where usuario=? and fechasalida=? and articulo=?";
			pstm = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
			pstm.setInt(1, s.getUsuario());
			pstm.setInt(3, s.getArticulo());
			pstm.setTimestamp(2, java.sql.Timestamp.valueOf(s.getFechaSalida()));
			rs = pstm.executeQuery();

			// Preparar la actualizacion.
			if (rs.first()) {
				System.out.print("id:"+rs.getInt(1)+ s.getUsuario()+" "+ s.getArticulo());
				sql = "UPDATE salida" + " SET   fechadevolucion = ? " + " WHERE idsalida=?";
				pstm = con.prepareStatement(sql);
				pstm.setTimestamp(1, java.sql.Timestamp.valueOf(s.getFechaDevolucion()));
				pstm.setInt(2, rs.getInt(1));
				// Ejecutar la actualizacion
				int actualizados = pstm.executeUpdate();
				if (actualizados == 0)	throw new BusinessException("La salida a modificar no existe");
			} else	throw new BusinessException("No se puede actualizar fecha");

		} catch (SQLException e) {
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}

	}

	public boolean devolver(Salida s) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		boolean estado = false;
		
		try {
			// 1. Buscamos el préstamo ACTIVO (fechadevolucion IS NULL) de ese usuario y artículo.
			//    Añadimos TYPE_SCROLL_SENSITIVE y CONCUR_UPDATABLE para poder llamar a rs.first() abajo
			String sql = "SELECT * FROM salida WHERE usuario = ? AND articulo = ? AND fechadevolucion IS NULL";
			pstm = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
			pstm.setInt(1, s.getUsuario());
			pstm.setInt(2, s.getArticulo());
			rs = pstm.executeQuery();

			// 2. Si existe ese préstamo abierto en la base de datos...
			if (rs.first()) {
				// Recuperamos su clave primaria (idsalida) y la fecha en la que salió el artículo
				int idSalida = rs.getInt("idsalida");
				LocalDateTime fechaSal = rs.getTimestamp("fechasalida").toLocalDateTime();
				LocalDateTime fechaDev = s.getFechaDevolucion();

				// 3. REGLA DE NEGOCIO c2:
				//    - No puede ser anterior a fechasalida -> isBefore(fechaSal)
				//    - No puede superar en más de 30 días a fechasalida -> isAfter(fechaSal.plusDays(30))
				if (fechaDev.isBefore(fechaSal)) {
					throw new BusinessException("Error: La fecha de devolución no puede ser anterior a la de salida (" + fechaSal + ")");
				} else if (fechaDev.isAfter(fechaSal.plusDays(30))) {
					throw new BusinessException("Error: Han pasado más de 30 días desde la fecha de salida (" + fechaSal + ")");
				} else {
					// 4. Cerramos el primer ResultSet y PreparedStatement antes de reutilizar pstm
					ConexionJdbc.cerrar(rs);
					ConexionJdbc.cerrar(pstm);

					// 5. Ejecutamos el UPDATE rellenando los 4 interrogantes en orden correlativo (1, 2, 3, 4)
					sql = "UPDATE salida SET fechadevolucion = ? WHERE idsalida = ? AND usuario = ? AND articulo = ?";
					pstm = con.prepareStatement(sql);
					pstm.setTimestamp(1, java.sql.Timestamp.valueOf(fechaDev));
					pstm.setInt(2, idSalida);
					pstm.setInt(3, s.getUsuario());
					pstm.setInt(4, s.getArticulo());

					pstm.executeUpdate();
					estado = true;
				}
			} else {
				// Si no hay ninguna fila con fechadevolucion IS NULL para ese usuario y artículo
				throw new BusinessException("No existe ningún préstamo activo para ese usuario y artículo");
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al registrar la devolución");
		} finally {
			// 6. Cerramos siempre los recursos abiertos (la Connection la cierra la Interfaz)
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
		
		return estado;

	}
	
	
	// INFORME d.4: Listar el nombre de los usuarios y su grupo o departamento
		// que han realizado algún préstamo entre dos fechas introducidas por el usuario
		public List<String> buscar_fechas(LocalDate fechaInicio, LocalDate fechaFin) throws BusinessException {

			// 1. Lista de String donde guardaremos cada fila ya formateada.
			//    Mezclamos datos de 4 tablas ('salida', 'usuario', 'grupo' y 'departamento'),
			//    por lo que devolvemos directamente las líneas listas para imprimir
			List<String> result = new ArrayList<String>();

			// 2. Pedimos la conexión activa que previamente abrió la clase de la interfaz
			Connection con = ConexionJdbc.getConnection();

			// 3. Declaramos PreparedStatement y ResultSet fuera del try para cerrarlos en el finally
			PreparedStatement pstm = null;
			ResultSet rs = null;

			try {
				// 4. Consulta SQL con doble LEFT JOIN y DISTINCT:
				//    - DISTINCT evita que un mismo usuario salga repetido si hizo varios préstamos en esas fechas
				//    - Incluimos u.idusuario para que DISTINCT diferencie a dos usuarios llamados igual
				//    - Ponemos alias (AS grupo, AS dept) porque ambas tablas tienen una columna llamada 'nombre'
				String sql = "SELECT DISTINCT u.idusuario, u.nombre, u.apellido1, "
						+ "g.nombre AS grupo, d.nombre AS dept "
						+ "FROM salida s "
						// Unimos 'salida' con 'usuario' para saber quién pidió el préstamo
						+ "JOIN usuario u ON s.usuario = u.idusuario "
						// Unimos con 'grupo' por LEFT JOIN (los alumnos tienen grupo, los profesores tienen NULL)
						+ "LEFT JOIN grupo g ON u.grupo = g.idgrupo "
						// Unimos con 'departamento' por LEFT JOIN (los profesores tienen dept, los alumnos tienen NULL)
						+ "LEFT JOIN departamento d ON u.departamento = d.iddepartamento "
						// Extraemos solo la fecha (sin hora) de 'fechasalida' para incluir todo el día límite
						+ "WHERE DATE(s.fechasalida) BETWEEN ? AND ? "
						+ "ORDER BY u.apellido1, u.nombre";

				// 5. Preparamos la consulta y asignamos las dos fechas (convirtiendo LocalDate -> java.sql.Date)
				pstm = con.prepareStatement(sql);
				pstm.setDate(1, java.sql.Date.valueOf(fechaInicio));
				pstm.setDate(2, java.sql.Date.valueOf(fechaFin));

				// 6. Ejecutamos la consulta y recorremos los usuarios encontrados
				rs = pstm.executeQuery();
				while (rs.next()) {
					String grupo = rs.getString("grupo");
					String dept = rs.getString("dept");

					// 7. Si el usuario tiene grupo (alumno), mostramos su grupo; si no, su departamento (profesor)
					String pertenencia = (grupo != null) ? "Grupo: " + grupo : "Departamento: " + dept;

					result.add(rs.getString("nombre") + " " + rs.getString("apellido1") + " | " + pertenencia);
				}

				// 8. Devolvemos la lista completa a la clase de la interfaz
				return result;

			} catch (SQLException e) {
				// 9. Transformamos cualquier fallo técnico de SQL en nuestra excepción de negocio
				e.printStackTrace();
				throw new BusinessException("Error al consultar los préstamos entre fechas");
			} finally {
				// 10. Cerramos siempre ResultSet y PreparedStatement (la Connection la cierra la Interfaz)
				ConexionJdbc.cerrar(rs);
				ConexionJdbc.cerrar(pstm);
			}
		}
	
	
	
	
}

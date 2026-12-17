package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Articulo;

public class DaoArticulo extends DaoGenerico<Articulo, Integer> {

	// EJERCICIO b1: Insertar un artículo nuevo
	@Override
	public void grabar(Articulo a) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			// 1. Preparamos el INSERT con los 8 campos obligatorios en el alta.
			//    (idarticulo va incluido porque en esta tabla NO es AUTO_INCREMENT)
			String sql = "INSERT INTO articulo "
					+ "(idarticulo, numserie, estado, fechaalta, usuarioalta, "
					+ "modelo, departamento, espacio) "
					+ "VALUES (?,?,?,?,?,?,?,?)";

			pstm = con.prepareStatement(sql);

			// 2. Rellenamos los 8 interrogantes (?) en orden:
			pstm.setInt(1, a.getIdArticulo());
			pstm.setString(2, a.getNumserie());

			// 3. RESTRICCIÓN 1: Al dar de alta un artículo, su estado SIEMPRE es "operativo"
			pstm.setString(3, "operativo");

			// 4. En Articulo.java la fecha es java.util.Date, pero MySQL exige java.sql.Date.
			//    Con .getTime() sacamos los milisegundos y construimos la fecha SQL
			pstm.setDate(4, new java.sql.Date(a.getFechaalta().getTime()));

			// 5. Usamos setObject() en los Integer porque si alguno viene a null
			//    setObject guarda NULL en MySQL, mientras que setInt lanzaría NullPointerException
			pstm.setObject(5, a.getUsuarioalta());
			pstm.setObject(6, a.getModelo());
			pstm.setObject(7, a.getDepartamento());
			pstm.setObject(8, a.getEspacio());

			// 6. Ejecutamos la inserción en la base de datos
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar el artículo");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	// Método de apoyo para consultar un artículo por su ID
	@Override
	public Articulo buscarPorId(Integer id) throws BusinessException {
		Articulo a = null;
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {
			String sql = "SELECT * FROM articulo WHERE idarticulo=?";
			pstm = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
			pstm.setInt(1, id);
			rs = pstm.executeQuery();

			if (rs.first()) {
				a = new Articulo();
				a.setIdArticulo(rs.getInt("idarticulo"));
				a.setNumserie(rs.getString("numserie"));
				a.setEstado(rs.getString("estado"));
				a.setFechaalta(rs.getDate("fechaalta"));
				a.setFechabaja(rs.getDate("fechabaja"));
				a.setUsuarioalta(rs.getInt("usuarioalta"));
				a.setUsuariobaja(rs.getInt("usuariobaja"));
				a.setModelo(rs.getInt("modelo"));
				a.setDepartamento(rs.getInt("departamento"));
				a.setEspacio(rs.getInt("espacio"));
				a.setDentrode(rs.getInt("dentrode"));
				a.setObservaciones(rs.getString("observaciones"));
			}
			return a;
		} catch (SQLException e) {
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	// EJERCICIO b2: Actualizar el estado entre "operativo" y "mantenimiento"
		public void actualizar_estado(Articulo a) throws BusinessException {
			Connection con = ConexionJdbc.getConnection();
			PreparedStatement pstm = null;
			ResultSet rs = null;

			try {
				// 1. Comprobamos primero que el nuevo estado que nos piden sea válido
				if (!a.getEstado().equals("operativo") && !a.getEstado().equals("mantenimiento")) {
					// Si intentan pasar "retirado" (o cualquier texto inventado), lo frenamos aquí
					if (a.getEstado().equals("retirado")) {
						throw new BusinessException("No se puede actualizar a retirado");
					} else {
						throw new BusinessException("El estado solo puede ser operativo o mantenimiento");
					}
				}

				// 2. PRIMERA CONSULTA: Buscamos el artículo en MySQL para ver su estado ACTUAL
				String sql = "SELECT * FROM articulo WHERE idarticulo = ?";
				pstm = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
				pstm.setInt(1, a.getIdArticulo());
				rs = pstm.executeQuery();

				// 3. Si rs.first() es true, el artículo existe en la base de datos
				if (rs.first()) {
					// Leemos el estado que tiene guardado AHORA MISMO en la tabla
					String estadoActual = rs.getString("estado");

					// REGLA 2: Si el artículo ya está "retirado", prohibido volver a activarlo
					if (estadoActual.equals("retirado")) {
						throw new BusinessException("No se puede actualizar si ya está retirado");
					}

					// Cerramos el primer PreparedStatement antes de reutilizar la variable para el UPDATE
					ConexionJdbc.cerrar(rs);
					ConexionJdbc.cerrar(pstm);

					// 4. Si pasa todas las comprobaciones, ejecutamos el UPDATE en MySQL
					sql = "UPDATE articulo SET estado = ? WHERE idarticulo = ?";
					pstm = con.prepareStatement(sql);
					pstm.setString(1, a.getEstado());      // Nuevo estado ("operativo" o "mantenimiento")
					pstm.setInt(2, a.getIdArticulo());     // ID del artículo a modificar
					pstm.executeUpdate();

				} else {
					// Si rs.first() fue false, ese idarticulo no existe en la tabla
					throw new BusinessException("No existe un artículo con este id");
				}

			} catch (SQLException e) {
				e.printStackTrace();
				throw new BusinessException("Error al actualizar el estado");
			} finally {
				// 5. Cerramos siempre los recursos abiertos (la Connection la cierra la Interfaz)
				ConexionJdbc.cerrar(rs);
				ConexionJdbc.cerrar(pstm);
			}
		}
		
		// EJERCICIO b3: Dar de baja (retirar) un artículo
		public void dar_baja(Articulo a) throws BusinessException {
			Connection con = ConexionJdbc.getConnection();
			PreparedStatement pstm = null;

			try {
				// 1. Buscamos el artículo en MySQL usando el método que ya tenemos en este mismo DAO
				Articulo artActual = buscarPorId(a.getIdArticulo());

				// 2. Si devuelve null, ese ID no existe en la tabla articulo
				if (artActual == null) {
					throw new BusinessException("No existe ningún artículo con ese ID");
				}

				// 3. Según el enunciado, solo los artículos en "operativo" o "mantenimiento"
				//    pueden pasar a retirado; si ya estaba "retirado", avisamos con excepción
				if (artActual.getEstado().equals("retirado")) {
					throw new BusinessException("El artículo ya está dado de baja (retirado)");
				}

				// 4. Preparamos el UPDATE:
				//    - fechabaja = curdate() pone automáticamente la fecha actual del servidor MySQL
				//    - estado = 'retirado' fija el estado definitivo
				//    - Los únicos '?' son usuariobaja (1) e idarticulo (2)
				String sql = "UPDATE articulo "
						+ "SET fechabaja = curdate(), usuariobaja = ?, estado = 'retirado' "
						+ "WHERE idarticulo = ?";

				pstm = con.prepareStatement(sql);

				// 5. Rellenamos los dos interrogantes en el orden exacto en que aparecen en el SQL
				pstm.setInt(1, a.getUsuariobaja());
				pstm.setInt(2, a.getIdArticulo());

				// 6. Ejecutamos la modificación en la base de datos
				pstm.executeUpdate();

			} catch (SQLException e) {
				e.printStackTrace();
				throw new BusinessException("Error al dar de baja el artículo");
			} finally {
				// 7. Cerramos siempre el PreparedStatement (la Connection la cierra la Interfaz)
				ConexionJdbc.cerrar(pstm);
			}
		}
		
		// EJERCICIO b4: Actualizar a 'retirado' todos los artículos que tengan fechabaja rellena
		public int mantenimientoRetirados() throws BusinessException {
			// 1. Cogemos la conexión que dejó abierta la clase de Interfaz
			Connection con = ConexionJdbc.getConnection();
			PreparedStatement pstm = null;

			try {
				// 2. Sentencia UPDATE masiva sin interrogantes (?) porque no recibe parámetros externos.
				//    ¡OJO AL SQL! Para comprobar nulos en MySQL se escribe siempre "IS NOT NULL"
				//    (nunca "!= NULL" ni "<> NULL", porque en SQL comparar con NULL devuelve falso)
				String sql = "UPDATE articulo SET estado = 'retirado' WHERE fechabaja IS NOT NULL";

				pstm = con.prepareStatement(sql);

				// 3. executeUpdate() ejecuta el cambio en MySQL y devuelve un entero (int)
				//    indicando exactamente cuántas filas han sido modificadas
				int filasActualizadas = pstm.executeUpdate();

				// 4. Devolvemos ese contador a la Interfaz para poder mostrarlo por consola
				return filasActualizadas;

			} catch (SQLException e) {
				e.printStackTrace();
				throw new BusinessException("Error al realizar el mantenimiento de artículos retirados");
			} finally {
				// 5. Cerramos el PreparedStatement (la Connection la cierra la Interfaz)
				ConexionJdbc.cerrar(pstm);
			}
		}
}
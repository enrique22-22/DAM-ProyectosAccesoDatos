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
		Connection con = null;
		PreparedStatement pstm = null;
		ResultSet rs = null;
		boolean estado = false;
		try {
			// Obtener la conexi�n a la base de datos
			con = ConexionJdbc.getConnection();
			// Comprobar que el registro salida sobre el que se quiere realizar la
			// devoluci�n existe
			String sql = "select * from salida where usuario=? and articulo=? and fechadevolucion is null";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, s.getUsuario());
			pstm.setInt(2, s.getArticulo());
			rs = pstm.executeQuery();
			//
			if (rs.first()) {
				LocalDateTime fechaSal = (rs.getTimestamp("fechaSalida")).toLocalDateTime();
				// Comprobar que la fecha de Salida sea anterior a las fecha de devoluci�n
				if ((s.getFechaDevolucion()).isBefore(fechaSal)) {
					throw new BusinessException("Fecha devolucion incorrecta");
				} else {
					// La fecha devoluci�n es correcta se actualiza en el registro, este UPDATE
					// es el que realiza la devoluaci�n
					sql = "update Salida set fechaDevolucion=? where idsalida=? and usuario=? and articulo=?";
					pstm = con.prepareStatement(sql);
					pstm.setTimestamp(1, java.sql.Timestamp.valueOf(s.getFechaDevolucion()));
					pstm.setInt(2, rs.getInt(1));
					pstm.setInt(2, s.getUsuario());
					pstm.setInt(3, s.getArticulo());
					pstm.executeUpdate();
					estado = true;
				}

			} else {// No existe el registro de salida sobre el que se quiere realizar la devoluci�n
				throw new BusinessException("Error al devolver");
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al prestar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		return estado;

	}
	// d4. Nombre de usuario y su grupo o departamento, de quienes hicieron un prestamo
		// entre dos fechas
	public List<String> buscar_fechas(LocalDateTime desde, LocalDateTime hasta) throws BusinessException {
		List<String> result = new ArrayList<String>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		PreparedStatement pstm2 = null;
		ResultSet rs = null;
		ResultSet rs2 = null;
		
		// List<Object[]> result
		try {
			// profesores (tipo 1) con su departamento
			String sqlProf = "SELECT DISTINCT u.nombre, u.apellido1, d.nombre AS departamento "
					+ "FROM salida s JOIN usuario u ON s.usuario = u.idusuario "
					+ "JOIN departamento d ON u.departamento = d.iddepartamento "
					+ "WHERE u.tipo = 1 AND s.fechasalida BETWEEN ? AND ? "
					+ "ORDER BY u.nombre";
			pstm = con.prepareStatement(sqlProf);
			pstm.setTimestamp(1, java.sql.Timestamp.valueOf(desde));
			pstm.setTimestamp(2, java.sql.Timestamp.valueOf(hasta));
			rs = pstm.executeQuery();
			while (rs.next()) {
				result.add(rs.getString("nombre") + " " + rs.getString("apellido1")
						+ " | Departamento: " + rs.getString("departamento"));
			}

			//  alumnos (tipo 2) con su grupo
			String sqlAlu = "SELECT DISTINCT u.nombre, u.apellido1, g.nombre AS grupo "
					+ "FROM salida s JOIN usuario u ON s.usuario = u.idusuario "
					+ "JOIN grupo g ON u.grupo = g.idgrupo "
					+ "WHERE u.tipo = 2 AND s.fechasalida BETWEEN ? AND ? "
					+ "ORDER BY u.nombre";
			pstm2 = con.prepareStatement(sqlAlu);
			pstm2.setTimestamp(1, java.sql.Timestamp.valueOf(desde));
			pstm2.setTimestamp(2, java.sql.Timestamp.valueOf(hasta));
			rs2 = pstm2.executeQuery();
			while (rs2.next()) {
				result.add(rs2.getString("nombre") + " " + rs2.getString("apellido1")
						+ " | Grupo: " + rs2.getString("grupo"));
			}

			return result;
		} catch (SQLException e) {
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
			ConexionJdbc.cerrar(pstm2);
		}
	}
}

package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Operacion;

public class DaoOperacion extends DaoGenerico<Operacion, Integer> {

	@Override
	public void grabar(Operacion o) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			// idOperacion es AUTO_INCREMENT
			String sql = "INSERT INTO operacion (login, isbn, tipoOperacion, estadoOperacion, "
					+ "fechaInicio, fechaFin, fechaFinReal) VALUES (?,?,?,?,?,?,?)";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, o.getLogin());
			pstm.setString(2, o.getIsbn());
			pstm.setString(3, o.getTipoOperacion());
			pstm.setString(4, o.getEstadoOperacion());
			pstm.setTimestamp(5, o.getFechaInicio() == null ? null : Timestamp.valueOf(o.getFechaInicio()));
			pstm.setTimestamp(6, o.getFechaFin() == null ? null : Timestamp.valueOf(o.getFechaFin()));
			pstm.setTimestamp(7, o.getFechaFinReal() == null ? null : Timestamp.valueOf(o.getFechaFinReal()));
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Operacion o) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "UPDATE operacion SET login=?, isbn=?, tipoOperacion=?, estadoOperacion=?, "
					+ "fechaInicio=?, fechaFin=?, fechaFinReal=? WHERE idOperacion=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, o.getLogin());
			pstm.setString(2, o.getIsbn());
			pstm.setString(3, o.getTipoOperacion());
			pstm.setString(4, o.getEstadoOperacion());
			pstm.setTimestamp(5, o.getFechaInicio() == null ? null : Timestamp.valueOf(o.getFechaInicio()));
			pstm.setTimestamp(6, o.getFechaFin() == null ? null : Timestamp.valueOf(o.getFechaFin()));
			pstm.setTimestamp(7, o.getFechaFinReal() == null ? null : Timestamp.valueOf(o.getFechaFinReal()));
			pstm.setInt(8, o.getIdOperacion());
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Operacion o) throws BusinessException {
		borrar(o.getIdOperacion());
	}

	@Override
	public void borrar(Integer id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			pstm = con.prepareStatement("DELETE FROM operacion WHERE idOperacion=?");
			pstm.setInt(1, id);
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al eliminar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Operacion buscarPorId(Integer id) throws BusinessException {
		Operacion o = null;
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			pstm = con.prepareStatement("SELECT * FROM operacion WHERE idOperacion=?");
			pstm.setInt(1, id);
			rs = pstm.executeQuery();
			if (rs.first()) {
				o = crearOperacion(rs);
			}
			return o;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	@Override
	public List<Operacion> buscarTodos() throws BusinessException {
		List<Operacion> result = new ArrayList<>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			pstm = con.prepareStatement("SELECT * FROM operacion ORDER BY idOperacion");
			rs = pstm.executeQuery();
			while (rs.next()) {
				result.add(crearOperacion(rs));
			}
			return result;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	private Operacion crearOperacion(ResultSet rs) throws SQLException {
		Operacion o = new Operacion();
		o.setIdOperacion(rs.getInt("idOperacion"));
		o.setLogin(rs.getString("login"));
		o.setIsbn(rs.getString("isbn"));
		o.setTipoOperacion(rs.getString("tipoOperacion"));
		o.setEstadoOperacion(rs.getString("estadoOperacion"));
		Timestamp inicio = rs.getTimestamp("fechaInicio");
		o.setFechaInicio(inicio == null ? null : inicio.toLocalDateTime());
		Timestamp fin = rs.getTimestamp("fechaFin");
		o.setFechaFin(fin == null ? null : fin.toLocalDateTime());
		Timestamp finReal = rs.getTimestamp("fechaFinReal");
		o.setFechaFinReal(finReal == null ? null : finReal.toLocalDateTime());
		return o;
	}
	
	
	//Ejercicio 5 - apartado b).
	public Integer devolucion_libro(String login, String isbn, LocalDateTime fechaDevolucion) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Integer idOperacion = null;
		
		if (fechaDevolucion == null) {
			System.out.println("La fecha de devolución no puede ser nula.");
			return null;
		}
		
		try {
			String sql = "SELECT idOperacion, fechaInicio, fechaFin "
					+ "FROM operacion "
					+ "WHERE login = ? AND isbn = ? "
					+ "AND tipoOperacion = 'PRESTAMO' AND estadoOperacion = 'ACTIVA'";
			
			pstm = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
			pstm.setString(1, login);
			pstm.setString(2, isbn);

			rs = pstm.executeQuery();
			
			// Si hay préstamo ACTIVO (mejor rs.next() que rs.first())
			if (rs.first()) {
				// Leer como Timestamp para evitar el AbstractMethodError de DBCP antiguo
				Timestamp tsInicio = rs.getTimestamp("fechaInicio");
				Timestamp tsFin = rs.getTimestamp("fechaFin");

				// Evita NullPointerException si alguna fecha viene a NULL en la BD
				if (tsInicio == null || tsFin == null) {
					System.out.println("No se puede devolver el préstamo: faltan fechas en la base de datos.");
					return null;
				}

				// Pasar a LocalDateTime para comparar con .isAfter()
				LocalDateTime fechaInicio = tsInicio.toLocalDateTime();
				LocalDateTime fechaFin = tsFin.toLocalDateTime();

				if (!fechaDevolucion.isAfter(fechaInicio)) { // Anterior o igual a inicio -> no deja
					System.out.println("No se puede realizar la devolución: la fecha debe ser posterior a la fecha de inicio (" + fechaInicio + ").");
				} else if (fechaDevolucion.isAfter(fechaFin)) { // Posterior a fin -> multa
					System.out.println("No se puede realizar la devolución: se ha superado la fecha fin (" + fechaFin + "). Se inicializa el proceso de multa.");
				} else { // Fecha válida: guardamos el ID para el UPDATE
					idOperacion = rs.getInt("idOperacion");
				}

			} else { // No encontró ningún préstamo ACTIVO para ese login e isbn
				System.out.println("No se puede devolver el préstamo: no existe un préstamo ACTIVO para ese usuario e ISBN.");
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al registrar la devolución");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
		
		return idOperacion;
		
	}
	
	// Ejercicio 5 - apartado c)
	public boolean registrarDevolucion(String login, String isbn, LocalDateTime fechaDevolucion) throws BusinessException {
		// 1. Validar antes de tocar la BD (si falla, devolucion_libro ya imprime el motivo)
		Integer idOperacion = devolucion_libro(login, isbn, fechaDevolucion);
		if (idOperacion == null) {
			return false;
		}

		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		boolean devuelto = false;

		try {
			// Comprueba en tu .sql el nombre exacto de fechaFinReal y si el ENUM es 'HISTORICO'
			String sql = "UPDATE operacion "
					+ "SET estadoOperacion = 'HISTORICO', fechaFinReal = ? "
					+ "WHERE idOperacion = ?";

			pstm = con.prepareStatement(sql);
			pstm.setTimestamp(1, Timestamp.valueOf(fechaDevolucion)); // evita fallos de LocalDateTime en DBCP/Connector antiguo
			pstm.setInt(2, idOperacion);

			// executeUpdate() para UPDATE (no executeQuery()). Devuelve las filas modificadas.
			int filas = pstm.executeUpdate();
			if (filas > 0) {
				devuelto = true;
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar la devolución");
		} finally {
			ConexionJdbc.cerrar(pstm); // aquí no hay ResultSet que cerrar
		}

		return devuelto;
	}
	
	
}

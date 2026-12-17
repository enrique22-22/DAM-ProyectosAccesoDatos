package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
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
}

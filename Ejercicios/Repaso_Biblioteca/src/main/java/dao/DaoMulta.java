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
import pojos.Multa;

public class DaoMulta extends DaoGenerico<Multa, Integer> {

	@Override
	public void grabar(Multa m) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			// idMulta es AUTO_INCREMENT
			String sql = "INSERT INTO multa (login, fechaInicio, fechaFin, estadoMulta) VALUES (?,?,?,?)";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, m.getLogin());
			pstm.setTimestamp(2, m.getFechaInicio() == null ? null : Timestamp.valueOf(m.getFechaInicio()));
			pstm.setTimestamp(3, m.getFechaFin() == null ? null : Timestamp.valueOf(m.getFechaFin()));
			pstm.setString(4, m.getEstadoMulta());
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Multa m) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "UPDATE multa SET login=?, fechaInicio=?, fechaFin=?, estadoMulta=? WHERE idMulta=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, m.getLogin());
			pstm.setTimestamp(2, m.getFechaInicio() == null ? null : Timestamp.valueOf(m.getFechaInicio()));
			pstm.setTimestamp(3, m.getFechaFin() == null ? null : Timestamp.valueOf(m.getFechaFin()));
			pstm.setString(4, m.getEstadoMulta());
			pstm.setInt(5, m.getIdMulta());
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Multa m) throws BusinessException {
		borrar(m.getIdMulta());
	}

	@Override
	public void borrar(Integer id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			pstm = con.prepareStatement("DELETE FROM multa WHERE idMulta=?");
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
	public Multa buscarPorId(Integer id) throws BusinessException {
		Multa m = null;
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			pstm = con.prepareStatement("SELECT * FROM multa WHERE idMulta=?");
			pstm.setInt(1, id);
			rs = pstm.executeQuery();
			if (rs.first()) {
				m = crearMulta(rs);
			}
			return m;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public List<Multa> buscarTodos() throws BusinessException {
		List<Multa> result = new ArrayList<>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			pstm = con.prepareStatement("SELECT * FROM multa ORDER BY idMulta");
			rs = pstm.executeQuery();
			while (rs.next()) {
				result.add(crearMulta(rs));
			}
			return result;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	private Multa crearMulta(ResultSet rs) throws SQLException {
		Multa m = new Multa();
		m.setIdMulta(rs.getInt("idMulta"));
		m.setLogin(rs.getString("login"));
		Timestamp inicio = rs.getTimestamp("fechaInicio");
		m.setFechaInicio(inicio == null ? null : inicio.toLocalDateTime());
		Timestamp fin = rs.getTimestamp("fechaFin");
		m.setFechaFin(fin == null ? null : fin.toLocalDateTime());
		m.setEstadoMulta(rs.getString("estadoMulta"));
		return m;
	}
}

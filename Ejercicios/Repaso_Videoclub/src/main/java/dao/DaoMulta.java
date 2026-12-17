package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
		ResultSet rs = null;

		try {
			String sql = "INSERT INTO multa (login, fechaInicio, fechaFin, estadoMulta) "
					+ "VALUES (?, ?, ?, ?)";

			pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			pstm.setString(1, m.getLogin());

			if (m.getFechaInicio() != null) {
				pstm.setTimestamp(2, Timestamp.valueOf(m.getFechaInicio()));
			} else {
				pstm.setTimestamp(2, null);
			}

			if (m.getFechaFin() != null) {
				pstm.setTimestamp(3, Timestamp.valueOf(m.getFechaFin()));
			} else {
				pstm.setTimestamp(3, null);
			}

			pstm.setString(4, m.getEstadoMulta());
			pstm.executeUpdate();

			rs = pstm.getGeneratedKeys();
			if (rs.next()) {
				m.setIdMulta(rs.getInt(1));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al grabar la multa");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Multa m) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "UPDATE multa "
					+ "SET login = ?, fechaInicio = ?, fechaFin = ?, estadoMulta = ? "
					+ "WHERE idMulta = ?";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, m.getLogin());

			if (m.getFechaInicio() != null) {
				pstm.setTimestamp(2, Timestamp.valueOf(m.getFechaInicio()));
			} else {
				pstm.setTimestamp(2, null);
			}

			if (m.getFechaFin() != null) {
				pstm.setTimestamp(3, Timestamp.valueOf(m.getFechaFin()));
			} else {
				pstm.setTimestamp(3, null);
			}

			pstm.setString(4, m.getEstadoMulta());
			pstm.setInt(5, m.getIdMulta());
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar la multa");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Multa m) throws BusinessException {
		borrar(m.getIdMulta());
	}

	@Override
	public void borrar(Integer idMulta) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "DELETE FROM multa WHERE idMulta = ?";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idMulta);
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al borrar la multa");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Multa buscarPorId(Integer idMulta) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Multa m = null;

		try {
			String sql = "SELECT idMulta, login, fechaInicio, fechaFin, estadoMulta "
					+ "FROM multa WHERE idMulta = ?";

			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idMulta);
			rs = pstm.executeQuery();

			if (rs.next()) {
				m = new Multa();
				m.setIdMulta(rs.getInt("idMulta"));
				m.setLogin(rs.getString("login"));

				Timestamp tsInicio = rs.getTimestamp("fechaInicio");
				if (tsInicio != null) {
					m.setFechaInicio(tsInicio.toLocalDateTime());
				}

				Timestamp tsFin = rs.getTimestamp("fechaFin");
				if (tsFin != null) {
					m.setFechaFin(tsFin.toLocalDateTime());
				}

				m.setEstadoMulta(rs.getString("estadoMulta"));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar la multa por ID");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return m;
	}

	@Override
	public List<Multa> buscarTodos() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Multa> lista = new ArrayList<>();

		try {
			String sql = "SELECT idMulta, login, fechaInicio, fechaFin, estadoMulta FROM multa";

			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				Multa m = new Multa();
				m.setIdMulta(rs.getInt("idMulta"));
				m.setLogin(rs.getString("login"));

				Timestamp tsInicio = rs.getTimestamp("fechaInicio");
				if (tsInicio != null) {
					m.setFechaInicio(tsInicio.toLocalDateTime());
				}

				Timestamp tsFin = rs.getTimestamp("fechaFin");
				if (tsFin != null) {
					m.setFechaFin(tsFin.toLocalDateTime());
				}

				m.setEstadoMulta(rs.getString("estadoMulta"));
				lista.add(m);
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al listar las multas");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return lista;
	}
}
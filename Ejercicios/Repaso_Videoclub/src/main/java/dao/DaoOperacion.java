package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// Ajusta estos dos imports al nombre exacto de paquete que tengas en tu proyecto (o usa Ctrl+Shift+O en Eclipse)
import jdbc.ConexionJdbc;
import excepciones.BusinessException;
import pojos.Operacion;

public class DaoOperacion extends DaoGenerico<Operacion, Integer> {

	@Override
	public void grabar(Operacion o) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {
			String sql = "INSERT INTO operacion "
					+ "(login, codigo, tipoOperacion, estadoOperacion, fechaInicio, fechaFin, fechaFinReal) "
					+ "VALUES (?, ?, ?, ?, ?, ?, ?)";

			pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			pstm.setString(1, o.getLogin());
			pstm.setString(2, o.getCodigo());
			pstm.setString(3, o.getTipoOperacion());
			pstm.setString(4, o.getEstadoOperacion());

			if (o.getFechaInicio() != null) {
				pstm.setTimestamp(5, Timestamp.valueOf(o.getFechaInicio()));
			} else {
				pstm.setTimestamp(5, null);
			}

			if (o.getFechaFin() != null) {
				pstm.setTimestamp(6, Timestamp.valueOf(o.getFechaFin()));
			} else {
				pstm.setTimestamp(6, null);
			}

			if (o.getFechaFinReal() != null) {
				pstm.setTimestamp(7, Timestamp.valueOf(o.getFechaFinReal()));
			} else {
				pstm.setTimestamp(7, null);
			}

			pstm.executeUpdate();

			rs = pstm.getGeneratedKeys();
			if (rs.next()) {
				o.setIdOperacion(rs.getInt(1));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al grabar la operación");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Operacion o) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "UPDATE operacion "
					+ "SET login = ?, codigo = ?, tipoOperacion = ?, estadoOperacion = ?, "
					+ "fechaInicio = ?, fechaFin = ?, fechaFinReal = ? "
					+ "WHERE idOperacion = ?";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, o.getLogin());
			pstm.setString(2, o.getCodigo());
			pstm.setString(3, o.getTipoOperacion());
			pstm.setString(4, o.getEstadoOperacion());

			if (o.getFechaInicio() != null) {
				pstm.setTimestamp(5, Timestamp.valueOf(o.getFechaInicio()));
			} else {
				pstm.setTimestamp(5, null);
			}

			if (o.getFechaFin() != null) {
				pstm.setTimestamp(6, Timestamp.valueOf(o.getFechaFin()));
			} else {
				pstm.setTimestamp(6, null);
			}

			if (o.getFechaFinReal() != null) {
				pstm.setTimestamp(7, Timestamp.valueOf(o.getFechaFinReal()));
			} else {
				pstm.setTimestamp(7, null);
			}

			pstm.setInt(8, o.getIdOperacion());
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar la operación");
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
			String sql = "DELETE FROM operacion WHERE idOperacion = ?";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, id);
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al borrar la operación");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Operacion buscarPorId(Integer id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Operacion o = null;

		try {
			String sql = "SELECT idOperacion, login, codigo, tipoOperacion, estadoOperacion, "
					+ "fechaInicio, fechaFin, fechaFinReal "
					+ "FROM operacion WHERE idOperacion = ?";

			pstm = con.prepareStatement(sql);
			pstm.setInt(1, id);
			rs = pstm.executeQuery();

			if (rs.next()) {
				o = new Operacion();
				o.setIdOperacion(rs.getInt("idOperacion"));
				o.setLogin(rs.getString("login"));
				o.setCodigo(rs.getString("codigo"));
				o.setTipoOperacion(rs.getString("tipoOperacion"));
				o.setEstadoOperacion(rs.getString("estadoOperacion"));

				Timestamp tsInicio = rs.getTimestamp("fechaInicio");
				if (tsInicio != null) {
					o.setFechaInicio(tsInicio.toLocalDateTime());
				}

				Timestamp tsFin = rs.getTimestamp("fechaFin");
				if (tsFin != null) {
					o.setFechaFin(tsFin.toLocalDateTime());
				}

				Timestamp tsFinReal = rs.getTimestamp("fechaFinReal");
				if (tsFinReal != null) {
					o.setFechaFinReal(tsFinReal.toLocalDateTime());
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar la operación por ID");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return o;
	}

	@Override
	public List<Operacion> buscarTodos() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Operacion> lista = new ArrayList<>();

		try {
			String sql = "SELECT idOperacion, login, codigo, tipoOperacion, estadoOperacion, "
					+ "fechaInicio, fechaFin, fechaFinReal "
					+ "FROM operacion";

			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				Operacion o = new Operacion();
				o.setIdOperacion(rs.getInt("idOperacion"));
				o.setLogin(rs.getString("login"));
				o.setCodigo(rs.getString("codigo"));
				o.setTipoOperacion(rs.getString("tipoOperacion"));
				o.setEstadoOperacion(rs.getString("estadoOperacion"));

				Timestamp tsInicio = rs.getTimestamp("fechaInicio");
				if (tsInicio != null) {
					o.setFechaInicio(tsInicio.toLocalDateTime());
				}

				Timestamp tsFin = rs.getTimestamp("fechaFin");
				if (tsFin != null) {
					o.setFechaFin(tsFin.toLocalDateTime());
				}

				Timestamp tsFinReal = rs.getTimestamp("fechaFinReal");
				if (tsFinReal != null) {
					o.setFechaFinReal(tsFinReal.toLocalDateTime());
				}

				lista.add(o);
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al listar las operaciones");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return lista;
	}

	// Aquí añadirás mañana los métodos de la práctica (filtro y devolución)
}
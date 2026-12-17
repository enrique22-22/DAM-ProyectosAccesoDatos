package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Socio;

public class DaoSocio extends DaoGenerico<Socio, String> {

	@Override
	public void grabar(Socio s) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "INSERT INTO socio "
					+ "(login, password, email, nombre, apellido1, apellido2, "
					+ "tipoSocio, estadoSocio, calle, numero, ciudad, codigoPostal) "
					+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, s.getLogin());
			pstm.setString(2, s.getPassword());
			pstm.setString(3, s.getEmail());
			pstm.setString(4, s.getNombre());
			pstm.setString(5, s.getApellido1());
			pstm.setString(6, s.getApellido2());
			pstm.setString(7, s.getTipoSocio());
			pstm.setString(8, s.getEstadoSocio());
			pstm.setString(9, s.getCalle());

			if (s.getNumero() != null) {
				pstm.setInt(10, s.getNumero());
			} else {
				pstm.setNull(10, Types.INTEGER);
			}

			pstm.setString(11, s.getCiudad());
			pstm.setString(12, s.getCodigoPostal());

			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al grabar el socio");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Socio s) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "UPDATE socio "
					+ "SET password = ?, email = ?, nombre = ?, apellido1 = ?, apellido2 = ?, "
					+ "tipoSocio = ?, estadoSocio = ?, calle = ?, numero = ?, ciudad = ?, codigoPostal = ? "
					+ "WHERE login = ?";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, s.getPassword());
			pstm.setString(2, s.getEmail());
			pstm.setString(3, s.getNombre());
			pstm.setString(4, s.getApellido1());
			pstm.setString(5, s.getApellido2());
			pstm.setString(6, s.getTipoSocio());
			pstm.setString(7, s.getEstadoSocio());
			pstm.setString(8, s.getCalle());

			if (s.getNumero() != null) {
				pstm.setInt(9, s.getNumero());
			} else {
				pstm.setNull(9, Types.INTEGER);
			}

			pstm.setString(10, s.getCiudad());
			pstm.setString(11, s.getCodigoPostal());
			pstm.setString(12, s.getLogin());

			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar el socio");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Socio s) throws BusinessException {
		borrar(s.getLogin());
	}

	@Override
	public void borrar(String login) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "DELETE FROM socio WHERE login = ?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, login);
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al borrar el socio");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Socio buscarPorId(String login) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Socio s = null;

		try {
			String sql = "SELECT login, password, email, nombre, apellido1, apellido2, "
					+ "tipoSocio, estadoSocio, calle, numero, ciudad, codigoPostal "
					+ "FROM socio WHERE login = ?";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, login);
			rs = pstm.executeQuery();

			if (rs.next()) {
				s = new Socio();
				s.setLogin(rs.getString("login"));
				s.setPassword(rs.getString("password"));
				s.setEmail(rs.getString("email"));
				s.setNombre(rs.getString("nombre"));
				s.setApellido1(rs.getString("apellido1"));
				s.setApellido2(rs.getString("apellido2"));
				s.setTipoSocio(rs.getString("tipoSocio"));
				s.setEstadoSocio(rs.getString("estadoSocio"));
				s.setCalle(rs.getString("calle"));

				int num = rs.getInt("numero");
				if (!rs.wasNull()) {
					s.setNumero(num);
				}

				s.setCiudad(rs.getString("ciudad"));
				s.setCodigoPostal(rs.getString("codigoPostal"));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar el socio por login");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return s;
	}

	@Override
	public List<Socio> buscarTodos() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Socio> lista = new ArrayList<>();

		try {
			String sql = "SELECT login, password, email, nombre, apellido1, apellido2, "
					+ "tipoSocio, estadoSocio, calle, numero, ciudad, codigoPostal "
					+ "FROM socio";

			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				Socio s = new Socio();
				s.setLogin(rs.getString("login"));
				s.setPassword(rs.getString("password"));
				s.setEmail(rs.getString("email"));
				s.setNombre(rs.getString("nombre"));
				s.setApellido1(rs.getString("apellido1"));
				s.setApellido2(rs.getString("apellido2"));
				s.setTipoSocio(rs.getString("tipoSocio"));
				s.setEstadoSocio(rs.getString("estadoSocio"));
				s.setCalle(rs.getString("calle"));

				int num = rs.getInt("numero");
				if (!rs.wasNull()) {
					s.setNumero(num);
				}

				s.setCiudad(rs.getString("ciudad"));
				s.setCodigoPostal(rs.getString("codigoPostal"));

				lista.add(s);
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al listar los socios");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return lista;
	}
}

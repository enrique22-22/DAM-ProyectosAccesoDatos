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
import pojos.Veterinario;

public class DaoVeterinario extends DaoGenerico<Veterinario, String> {

	@Override
	public void grabar(Veterinario v) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "INSERT INTO veterinario "
					+ "(numColegiado, nombre, apellidos, especialidad, activo) "
					+ "VALUES (?, ?, ?, ?, ?)";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, v.getNumColegiado());
			pstm.setString(2, v.getNombre());
			pstm.setString(3, v.getApellidos());
			pstm.setString(4, v.getEspecialidad());

			if (v.getActivo() != null) {
				pstm.setBoolean(5, v.getActivo());
			} else {
				pstm.setNull(5, Types.BOOLEAN);
			}

			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al grabar el veterinario");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Veterinario v) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "UPDATE veterinario "
					+ "SET nombre = ?, apellidos = ?, especialidad = ?, activo = ? "
					+ "WHERE numColegiado = ?";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, v.getNombre());
			pstm.setString(2, v.getApellidos());
			pstm.setString(3, v.getEspecialidad());

			if (v.getActivo() != null) {
				pstm.setBoolean(4, v.getActivo());
			} else {
				pstm.setNull(4, Types.BOOLEAN);
			}

			pstm.setString(5, v.getNumColegiado());
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar el veterinario");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Veterinario v) throws BusinessException {
		borrar(v.getNumColegiado());
	}

	@Override
	public void borrar(String numColegiado) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "DELETE FROM veterinario WHERE numColegiado = ?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, numColegiado);
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al borrar el veterinario");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Veterinario buscarPorId(String numColegiado) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Veterinario v = null;

		try {
			String sql = "SELECT numColegiado, nombre, apellidos, especialidad, activo "
					+ "FROM veterinario WHERE numColegiado = ?";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, numColegiado);
			rs = pstm.executeQuery();

			if (rs.next()) {
				v = new Veterinario();
				v.setNumColegiado(rs.getString("numColegiado"));
				v.setNombre(rs.getString("nombre"));
				v.setApellidos(rs.getString("apellidos"));
				v.setEspecialidad(rs.getString("especialidad"));

				boolean activo = rs.getBoolean("activo");
				if (!rs.wasNull()) {
					v.setActivo(activo);
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar el veterinario por número de colegiado");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return v;
	}

	@Override
	public List<Veterinario> buscarTodos() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Veterinario> lista = new ArrayList<>();

		try {
			String sql = "SELECT numColegiado, nombre, apellidos, especialidad, activo "
					+ "FROM veterinario ORDER BY numColegiado";

			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				Veterinario v = new Veterinario();
				v.setNumColegiado(rs.getString("numColegiado"));
				v.setNombre(rs.getString("nombre"));
				v.setApellidos(rs.getString("apellidos"));
				v.setEspecialidad(rs.getString("especialidad"));

				boolean activo = rs.getBoolean("activo");
				if (!rs.wasNull()) {
					v.setActivo(activo);
				}

				lista.add(v);
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al listar los veterinarios");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return lista;
	}
}

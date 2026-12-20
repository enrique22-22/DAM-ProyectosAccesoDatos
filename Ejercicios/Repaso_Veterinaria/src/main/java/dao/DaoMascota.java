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
import pojos.Mascota;

public class DaoMascota extends DaoGenerico<Mascota, Integer> {

	@Override
	public void grabar(Mascota m) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {
			String sql = "INSERT INTO mascota "
					+ "(nombre, especie, raza, pesoKg, dniDuenyo, fechaRegistro) "
					+ "VALUES (?, ?, ?, ?, ?, ?)";

			pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

			pstm.setString(1, m.getNombre());
			pstm.setString(2, m.getEspecie());
			pstm.setString(3, m.getRaza());
			pstm.setObject(4, m.getPesoKg());
			pstm.setString(5, m.getDniDuenyo());
			pstm.setTimestamp(6, m.getFechaRegistro() == null ? null : Timestamp.valueOf(m.getFechaRegistro()));
			pstm.executeUpdate();

			rs = pstm.getGeneratedKeys();
			if (rs.next()) {
				m.setIdMascota(rs.getInt(1));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al grabar la mascota");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Mascota m) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "UPDATE mascota "
					+ "SET nombre = ?, especie = ?, raza = ?, pesoKg = ?, "
					+ "dniDuenyo = ?, fechaRegistro = ? "
					+ "WHERE idMascota = ?";

			pstm = con.prepareStatement(sql);
			pstm.setString(1, m.getNombre());
			pstm.setString(2, m.getEspecie());
			pstm.setString(3, m.getRaza());
			pstm.setObject(4, m.getPesoKg());
			pstm.setString(5, m.getDniDuenyo());
			pstm.setTimestamp(6, m.getFechaRegistro() == null ? null : Timestamp.valueOf(m.getFechaRegistro()));
			pstm.setInt(7, m.getIdMascota());
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar la mascota");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Mascota m) throws BusinessException {
		borrar(m.getIdMascota());
	}

	@Override
	public void borrar(Integer idMascota) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "DELETE FROM mascota WHERE idMascota = ?";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idMascota);
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al borrar la mascota");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Mascota buscarPorId(Integer idMascota) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Mascota m = null;

		try {
			String sql = "SELECT * FROM mascota WHERE idMascota = ?";

			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idMascota);
			rs = pstm.executeQuery();

			if (rs.next()) {
				m = new Mascota();
				m.setIdMascota(idMascota);
				m.setNombre(rs.getString("nombre"));
				m.setEspecie(rs.getString("especie"));
				m.setRaza(rs.getString("raza"));
				m.setPesoKg((Integer) rs.getObject("pesoKg"));
				m.setDniDuenyo(rs.getString("dniDuenyo"));
				m.setFechaRegistro(rs.getTimestamp("fechaRegistro") == null ? null : rs.getTimestamp("fechaRegistro").toLocalDateTime());

			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return m;
	}

	@Override
	public List<Mascota> buscarTodos() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Mascota> lista = new ArrayList<>();

		try {
			String sql = "SELECT * FROM mascota ORDER BY idMascota";

			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				lista.add(new Mascota(
						(Integer) rs.getObject("idMascota"),
						rs.getString("nombre"),
						rs.getString("especie"),
						rs.getString("raza"),
						(Integer) rs.getObject("pesoKg"),
						rs.getString("dniDuenyo"),
						rs.getTimestamp("fechaRegistro") == null ? null : rs.getTimestamp("fechaRegistro").toLocalDateTime()));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return lista;
	}
	
}
	

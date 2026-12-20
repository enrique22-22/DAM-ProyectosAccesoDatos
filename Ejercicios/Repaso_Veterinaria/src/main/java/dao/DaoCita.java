package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Cita;

public class DaoCita extends DaoGenerico<Cita, Integer> {

	@Override
	public void grabar(Cita c) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {
			String sql = "INSERT INTO cita "
					+ "(idMascota, numColegiado, tipoServicio, estadoCita, fechaCita, precio, observaciones) "
					+ "VALUES (?, ?, ?, ?, ?, ?, ?)";

			pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

			if (c.getIdMascota() != null) {
				pstm.setInt(1, c.getIdMascota());
			} else {
				pstm.setNull(1, Types.INTEGER);
			}

			pstm.setString(2, c.getNumColegiado());
			pstm.setString(3, c.getTipoServicio());
			pstm.setString(4, c.getEstadoCita());

			if (c.getFechaCita() != null) {
				pstm.setTimestamp(5, Timestamp.valueOf(c.getFechaCita()));
			} else {
				pstm.setTimestamp(5, null);
			}

			if (c.getPrecio() != null) {
				pstm.setInt(6, c.getPrecio());
			} else {
				pstm.setNull(6, Types.INTEGER);
			}

			pstm.setString(7, c.getObservaciones());
			pstm.executeUpdate();

			rs = pstm.getGeneratedKeys();
			if (rs.next()) {
				c.setIdCita(rs.getInt(1));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al grabar la cita");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Cita c) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "UPDATE cita "
					+ "SET idMascota = ?, numColegiado = ?, tipoServicio = ?, estadoCita = ?, "
					+ "fechaCita = ?, precio = ?, observaciones = ? "
					+ "WHERE idCita = ?";

			pstm = con.prepareStatement(sql);

			if (c.getIdMascota() != null) {
				pstm.setInt(1, c.getIdMascota());
			} else {
				pstm.setNull(1, Types.INTEGER);
			}

			pstm.setString(2, c.getNumColegiado());
			pstm.setString(3, c.getTipoServicio());
			pstm.setString(4, c.getEstadoCita());

			if (c.getFechaCita() != null) {
				pstm.setTimestamp(5, Timestamp.valueOf(c.getFechaCita()));
			} else {
				pstm.setTimestamp(5, null);
			}

			if (c.getPrecio() != null) {
				pstm.setInt(6, c.getPrecio());
			} else {
				pstm.setNull(6, Types.INTEGER);
			}

			pstm.setString(7, c.getObservaciones());
			pstm.setInt(8, c.getIdCita());
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar la cita");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Cita c) throws BusinessException {
		borrar(c.getIdCita());
	}

	@Override
	public void borrar(Integer idCita) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "DELETE FROM cita WHERE idCita = ?";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idCita);
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al borrar la cita");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Cita buscarPorId(Integer idCita) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Cita c = null;

		try {
			String sql = "SELECT idCita, idMascota, numColegiado, tipoServicio, estadoCita, "
					+ "fechaCita, precio, observaciones "
					+ "FROM cita WHERE idCita = ?";

			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idCita);
			rs = pstm.executeQuery();

			if (rs.next()) {
				c = new Cita();
				c.setIdCita(rs.getInt("idCita"));

				int idMascota = rs.getInt("idMascota");
				if (!rs.wasNull()) {
					c.setIdMascota(idMascota);
				}

				c.setNumColegiado(rs.getString("numColegiado"));
				c.setTipoServicio(rs.getString("tipoServicio"));
				c.setEstadoCita(rs.getString("estadoCita"));

				Timestamp tsCita = rs.getTimestamp("fechaCita");
				if (tsCita != null) {
					c.setFechaCita(tsCita.toLocalDateTime());
				}

				int precio = rs.getInt("precio");
				if (!rs.wasNull()) {
					c.setPrecio(precio);
				}

				c.setObservaciones(rs.getString("observaciones"));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar la cita por ID");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return c;
	}

	@Override
	public List<Cita> buscarTodos() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Cita> lista = new ArrayList<>();

		try {
			String sql = "SELECT idCita, idMascota, numColegiado, tipoServicio, estadoCita, "
					+ "fechaCita, precio, observaciones "
					+ "FROM cita ORDER BY idCita";

			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				Cita c = new Cita();
				c.setIdCita(rs.getInt("idCita"));

				int idMascota = rs.getInt("idMascota");
				if (!rs.wasNull()) {
					c.setIdMascota(idMascota);
				}

				c.setNumColegiado(rs.getString("numColegiado"));
				c.setTipoServicio(rs.getString("tipoServicio"));
				c.setEstadoCita(rs.getString("estadoCita"));

				Timestamp tsCita = rs.getTimestamp("fechaCita");
				if (tsCita != null) {
					c.setFechaCita(tsCita.toLocalDateTime());
				}

				int precio = rs.getInt("precio");
				if (!rs.wasNull()) {
					c.setPrecio(precio);
				}

				c.setObservaciones(rs.getString("observaciones"));
				lista.add(c);
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al listar las citas");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return lista;
	}

	// Aquí añadirás los métodos de la práctica (filtro dinámico y lógica de cancelación)
	
	// Ejercicio 4.
	public List<String> ejer4Veterinaria (String especie, Integer precioMax, String dniDuenyo) throws BusinessException {

		List<String> result = new ArrayList<String>();

		Connection con = ConexionJdbc.getConnection();

		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {

			// Alias en los dos "nombre" para que no choquen al leerlos en Java
			String sql = "SELECT m.nombre AS nombreMascota, m.especie, v.nombre AS nombreVeterinario, "
					+ "c.tipoServicio, c.precio, c.fechaCita "
					+ "FROM cita c "
					+ "JOIN mascota m ON c.idMascota = m.idMascota "
					+ "JOIN veterinario v ON c.numColegiado = v.numColegiado "
					+ "WHERE 1=1";

			// Cada filtro solo se añade al WHERE si trae valor
			if (especie != null && !especie.isEmpty()) {
				sql += " AND m.especie = ?";
			}

			if (precioMax != null) {
				sql += " AND c.precio <= ?"; // Al ser Integer solo se mira != null
			}

			if (dniDuenyo != null && !dniDuenyo.isEmpty()) {
				sql += " AND m.dniDuenyo LIKE ?";
			}

			sql += " ORDER BY c.fechaCita";

			pstm = con.prepareStatement(sql);

			// Mismos if y mismo orden para ir rellenando cada "?"
			int i = 1;
			if (especie != null && !especie.isEmpty()) {
				pstm.setString(i++, especie.toUpperCase()); // Pasa a mayúsculas para coincidir con el ENUM
			}

			if (precioMax != null) {
				pstm.setInt(i++, precioMax);
			}

			if (dniDuenyo != null && !dniDuenyo.isEmpty()) {
				pstm.setString(i++, "%" + dniDuenyo + "%"); // Los % van aquí, nunca pegados al "?" en el SQL
			}

			rs = pstm.executeQuery();

			while (rs.next()) {
				result.add(rs.getString("nombreMascota") + " | "
						+ rs.getString("especie") + " | "
						+ rs.getString("nombreVeterinario") + " | "
						+ rs.getString("tipoServicio") + " | "
						+ rs.getInt("precio") + " | "
						+ rs.getTimestamp("fechaCita"));
			}

			return result;

		} catch (SQLException e) {
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}
}

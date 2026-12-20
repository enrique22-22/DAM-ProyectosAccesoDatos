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
import pojos.Facturacion;

public class DaoFacturacion extends DaoGenerico<Facturacion, Integer> {

	@Override
	public void grabar(Facturacion f) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {
			String sql = "INSERT INTO facturacion (idCita, fechaEmision, importeTotal, estadoPago) "
					+ "VALUES (?, ?, ?, ?)";

			pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

			if (f.getIdCita() != null) {
				pstm.setInt(1, f.getIdCita());
			} else {
				pstm.setNull(1, Types.INTEGER);
			}

			if (f.getFechaEmision() != null) {
				pstm.setTimestamp(2, Timestamp.valueOf(f.getFechaEmision()));
			} else {
				pstm.setTimestamp(2, null);
			}

			if (f.getImporteTotal() != null) {
				pstm.setInt(3, f.getImporteTotal());
			} else {
				pstm.setNull(3, Types.INTEGER);
			}

			pstm.setString(4, f.getEstadoPago());
			pstm.executeUpdate();

			rs = pstm.getGeneratedKeys();
			if (rs.next()) {
				f.setIdFactura(rs.getInt(1));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al grabar la factura");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Facturacion f) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "UPDATE facturacion "
					+ "SET idCita = ?, fechaEmision = ?, importeTotal = ?, estadoPago = ? "
					+ "WHERE idFactura = ?";

			pstm = con.prepareStatement(sql);

			if (f.getIdCita() != null) {
				pstm.setInt(1, f.getIdCita());
			} else {
				pstm.setNull(1, Types.INTEGER);
			}

			if (f.getFechaEmision() != null) {
				pstm.setTimestamp(2, Timestamp.valueOf(f.getFechaEmision()));
			} else {
				pstm.setTimestamp(2, null);
			}

			if (f.getImporteTotal() != null) {
				pstm.setInt(3, f.getImporteTotal());
			} else {
				pstm.setNull(3, Types.INTEGER);
			}

			pstm.setString(4, f.getEstadoPago());
			pstm.setInt(5, f.getIdFactura());
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar la factura");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Facturacion f) throws BusinessException {
		borrar(f.getIdFactura());
	}

	@Override
	public void borrar(Integer idFactura) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;

		try {
			String sql = "DELETE FROM facturacion WHERE idFactura = ?";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idFactura);
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al borrar la factura");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Facturacion buscarPorId(Integer idFactura) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		Facturacion f = null;

		try {
			String sql = "SELECT idFactura, idCita, fechaEmision, importeTotal, estadoPago "
					+ "FROM facturacion WHERE idFactura = ?";

			pstm = con.prepareStatement(sql);
			pstm.setInt(1, idFactura);
			rs = pstm.executeQuery();

			if (rs.next()) {
				f = new Facturacion();
				f.setIdFactura(rs.getInt("idFactura"));

				int idCita = rs.getInt("idCita");
				if (!rs.wasNull()) {
					f.setIdCita(idCita);
				}

				Timestamp tsEmision = rs.getTimestamp("fechaEmision");
				if (tsEmision != null) {
					f.setFechaEmision(tsEmision.toLocalDateTime());
				}

				int importeTotal = rs.getInt("importeTotal");
				if (!rs.wasNull()) {
					f.setImporteTotal(importeTotal);
				}

				f.setEstadoPago(rs.getString("estadoPago"));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar la factura por ID");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return f;
	}

	@Override
	public List<Facturacion> buscarTodos() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Facturacion> lista = new ArrayList<>();

		try {
			String sql = "SELECT idFactura, idCita, fechaEmision, importeTotal, estadoPago "
					+ "FROM facturacion ORDER BY idFactura";

			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();

			while (rs.next()) {
				Facturacion f = new Facturacion();
				f.setIdFactura(rs.getInt("idFactura"));

				int idCita = rs.getInt("idCita");
				if (!rs.wasNull()) {
					f.setIdCita(idCita);
				}

				Timestamp tsEmision = rs.getTimestamp("fechaEmision");
				if (tsEmision != null) {
					f.setFechaEmision(tsEmision.toLocalDateTime());
				}

				int importeTotal = rs.getInt("importeTotal");
				if (!rs.wasNull()) {
					f.setImporteTotal(importeTotal);
				}

				f.setEstadoPago(rs.getString("estadoPago"));
				lista.add(f);
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al listar las facturas");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}

		return lista;
	}
}
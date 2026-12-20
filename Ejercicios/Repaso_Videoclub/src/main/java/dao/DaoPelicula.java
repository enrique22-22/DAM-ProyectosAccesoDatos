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
import pojos.Pelicula;

public class DaoPelicula extends DaoGenerico<Pelicula, String>  {

	@Override
	public void grabar(Pelicula p) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		String sql;
		
		sql = "INSERT INTO pelicula (codigo, titulo, director, duracionMin, fechaAlta) VALUES(?, ?, ?, ?, ?)";
		try {
			pstm = con.prepareStatement(sql);
			pstm.setString(1, p.getCodigo());
			pstm.setString(2, p.getTitulo());
			pstm.setString(3, p.getDirector());
			pstm.setObject(4, p.getDuracionMin());
			pstm.setTimestamp(5, p.getFechaAlta() == null ? null : Timestamp.valueOf(p.getFechaAlta()));
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	@Override
	public void actualizar(Pelicula p) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "UPDATE pelicula SET titulo=?, director=?, duracionMin=?, fechaAlta=? "
					+ "WHERE codigo=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, p.getTitulo());
			pstm.setString(2, p.getDirector());
			pstm.setObject(3, p.getDuracionMin());
			pstm.setTimestamp(4, p.getFechaAlta() == null ? null : Timestamp.valueOf(p.getFechaAlta()));
			pstm.setString(5, p.getCodigo());
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	@Override
	public void borrar(Pelicula p) throws BusinessException {
		borrar(p.getCodigo());
	}
	
	@Override
	public void borrar(String id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "DELETE FROM pelicula WHERE codigo=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, id);
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al eliminar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	
	@Override
	public Pelicula buscarPorId(String id) throws BusinessException {
		
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		String sql;
		Pelicula p = null;
		
		sql = "SELECT * FROM pelicula WHERE codigo=?";
		try {
			pstm = con.prepareStatement(sql);
			pstm.setString(1, id);
			rs = pstm.executeQuery();
			
			if (rs.next()) {
				p = new Pelicula();
				p.setCodigo(id);
				p.setTitulo(rs.getString(2));
				p.setDirector(rs.getString(3));
				p.setDuracionMin((Integer) rs.getObject("duracionMin"));
				p.setFechaAlta(rs.getTimestamp("fechaAlta") == null ? null : rs.getTimestamp("fechaAlta").toLocalDateTime());
				
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
		
		return p;
	}
	
	@Override
	public List<Pelicula> buscarTodos() throws BusinessException {
		List<Pelicula> result = new ArrayList<>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			pstm = con.prepareStatement("SELECT * FROM pelicula ORDER BY codigo");
			rs = pstm.executeQuery();
			while (rs.next()) {
				result.add(new Pelicula(
						rs.getString("codigo"), 
						rs.getString("titulo"), 
						rs.getString("director"),
						(Integer) rs.getObject("duracionMin"),
						rs.getTimestamp("fechaAlta") == null ? null : rs.getTimestamp("fechaAlta").toLocalDateTime()));
			}
			return result;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	// Ejercicio 4.
		public List<String> ejer4(String login, String tipoOperacion) throws BusinessException {

			List<String> result = new ArrayList<String>();

			Connection con = ConexionJdbc.getConnection();

			PreparedStatement pstm = null;
			ResultSet rs = null;

			try {

				String sql = "SELECT p.titulo, p.director, o.fechaInicio "
						+ "FROM pelicula p "
						+ "JOIN operacion o ON p.codigo = o.codigo "
						+ "WHERE 1=1";

				if (login != null && !login.isEmpty()) {
					sql += " AND o.login = ?";
				}

				if (tipoOperacion != null && !tipoOperacion.isEmpty()) {
					sql += " AND o.tipoOperacion = ?";
				}

				sql += " ORDER BY o.fechaInicio";

				pstm = con.prepareStatement(sql);

				int i = 1;
				if (login != null && !login.isEmpty()) {
					pstm.setString(i++, login);
				}

				if (tipoOperacion != null && !tipoOperacion.isEmpty()) {
					pstm.setString(i++, tipoOperacion.toUpperCase());
				}

				rs = pstm.executeQuery();

				while (rs.next()) {
					result.add(rs.getString("titulo") + " | "
							+ rs.getString("director") + " | "
							+ rs.getTimestamp("fechaInicio"));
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

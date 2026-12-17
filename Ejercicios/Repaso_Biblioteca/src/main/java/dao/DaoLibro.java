package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Libro;

public class DaoLibro extends DaoGenerico<Libro, String> {

	@Override
	public void grabar(Libro l) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		String sql;
		
		sql = "INSERT INTO libro (isbn, titulo, autor, numPaginas, fechaAlta) VALUES(?, ?, ?, ?, ?)";
		try {
			pstm = con.prepareStatement(sql);
			pstm.setString(1, l.getIsbn());
			pstm.setString(2, l.getTitulo());
			pstm.setString(3, l.getAutor());
			pstm.setObject(4, l.getNumPaginas());
			pstm.setTimestamp(5, l.getFechaAlta() == null ? null : Timestamp.valueOf(l.getFechaAlta()));
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	@Override
	public void actualizar(Libro l) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "UPDATE libro SET titulo=?, autor=?, numPaginas=?, fechaAlta=? "
					+ "WHERE isbn=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, l.getTitulo());
			pstm.setString(2, l.getAutor());
			pstm.setObject(3, l.getNumPaginas());
			pstm.setTimestamp(4, l.getFechaAlta() == null ? null : Timestamp.valueOf(l.getFechaAlta()));
			pstm.setString(5, l.getIsbn());
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	@Override
	public void borrar(Libro l) throws BusinessException {
		borrar(l.getIsbn());
	}
	
	@Override
	public void borrar(String id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "DELETE FROM libro WHERE isbn=?";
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
	public Libro buscarPorId(String id) throws BusinessException {
		
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		String sql;
		Libro l = null;
		
		sql = "SELECT * FROM libro WHERE isbn=?";
		try {
			pstm = con.prepareStatement(sql);
			pstm.setString(1, id);
			rs = pstm.executeQuery();
			
			if (rs.first()) {
				l = new Libro();
				l.setIsbn(id);
				l.setTitulo(rs.getString(2));
				l.setAutor(rs.getString(3));
				l.setNumPaginas((Integer) rs.getObject("numPaginas"));
				l.setFechaAlta(rs.getTimestamp("fechaAlta") == null ? null : rs.getTimestamp("fechaAlta").toLocalDateTime());
				
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar");
		} finally {
			ConexionJdbc.cerrar(pstm);
			ConexionJdbc.cerrar(rs);
		}
		
		return l;
	}
	
	@Override
	public List<Libro> buscarTodos() throws BusinessException {
		List<Libro> result = new ArrayList<>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			pstm = con.prepareStatement("SELECT * FROM libro ORDER BY isbn");
			rs = pstm.executeQuery();
			while (rs.next()) {
				result.add(new Libro(
						rs.getString("isbn"), 
						rs.getString("titulo"), 
						rs.getString("autor"),
						(Integer) rs.getObject("numPaginas"),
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
	
	
	//Ejercicio 3.
	public List<String> ejer3 (String login, String tipoOperacion) throws BusinessException {

			List<String> result = new ArrayList<String>();
	
			// 2. Pedimos la conexión activa que previamente abrió la clase de la interfaz
			Connection con = ConexionJdbc.getConnection();
	
			PreparedStatement pstm = null;
			ResultSet rs = null;
	
			try {
				
				String sql = "SELECT l.titulo, l.autor, o.fechaInicio "
						+ "FROM operacion o "
						+ "JOIN libro l ON o.isbn = l.isbn "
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
							+ rs.getString("autor") + " | "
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

package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Usuario;

public class DaoUsuario extends DaoGenerico<Usuario, String> {

	@Override
	public void grabar(Usuario objeto) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		String sql;
		
		sql = "INSERT INTO USUARIO (login, password, email, nombre, apellido1, apellido2, tutor, depto, tipoUsuario, estadoUsuario, calle, numero, ciudad, codigoPostal) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try {
			pstm = con.prepareStatement(sql);
			pstm.setString(1, objeto.getLogin());
			pstm.setString(2, objeto.getPassword());
			pstm.setString(3, objeto.getEmail());
			pstm.setString(4, objeto.getNombre());
			pstm.setString(5, objeto.getApellido1());
			pstm.setString(6, objeto.getApellido2());
			pstm.setString(7, objeto.getTutor());
			pstm.setString(8, objeto.getDepto());
			pstm.setString(9, objeto.getTipoUsuario());
			pstm.setString(10, objeto.getEstadoUsuario());
			pstm.setString(11, objeto.getCalle());
			pstm.setInt(12, objeto.getNumero());
			pstm.setString(13, objeto.getCiudad());
			pstm.setString(14, objeto.getCodigoPostal());
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void actualizar(Usuario u) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "UPDATE usuario SET password=?, email=?, nombre=?, apellido1=?, apellido2=?, tutor=?, "
					+ "depto=?, tipoUsuario=?, estadoUsuario=?, calle=?, numero=?, ciudad=?, codigoPostal=? "
					+ "WHERE login=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, u.getPassword());
			pstm.setString(2, u.getEmail());
			pstm.setString(3, u.getNombre());
			pstm.setString(4, u.getApellido1());
			pstm.setString(5, u.getApellido2());
			pstm.setString(6, u.getTutor());
			pstm.setString(7, u.getDepto());
			pstm.setString(8, u.getTipoUsuario());
			pstm.setString(9, u.getEstadoUsuario());
			pstm.setString(10, u.getCalle());
			pstm.setObject(11, u.getNumero());
			pstm.setString(12, u.getCiudad());
			pstm.setString(13, u.getCodigoPostal());
			pstm.setString(14, u.getLogin());
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(Usuario u) throws BusinessException {
		borrar(u.getLogin());
	}

	@Override
	public List<Usuario> buscarTodos() throws BusinessException {
		List<Usuario> result = new ArrayList<>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			pstm = con.prepareStatement("SELECT * FROM usuario ORDER BY login");
			rs = pstm.executeQuery();
			while (rs.next()) {
				result.add(new Usuario(rs.getString("login"), rs.getString("password"), rs.getString("email"),
						rs.getString("nombre"), rs.getString("apellido1"), rs.getString("apellido2"),
						rs.getString("tutor"), rs.getString("depto"), rs.getString("tipoUsuario"),
						rs.getString("estadoUsuario"), rs.getString("calle"), rs.getInt("numero"),
						rs.getString("ciudad"), rs.getString("codigoPostal")));
			}
			return result;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public void borrar(String id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try{
			String sql = "DELETE FROM usuario WHERE login= ?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, id);
			pstm.executeUpdate();
		} catch (SQLException e){
			throw new BusinessException("Error al eliminar");
		} finally{
			ConexionJdbc.cerrar(pstm);
		}
	}
	

	@Override
	public Usuario buscarPorId(String id) throws BusinessException {
		
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		String sql;
		Usuario d = null;
		
		sql = "SELECT * FROM usuario WHERE login=?";
		try {
			pstm = con.prepareStatement(sql);
			pstm.setString(1, id);
			rs = pstm.executeQuery();
			
			if (rs.first()) {
				d = new Usuario();
				d.setLogin(id);
				d.setPassword(rs.getString(2));
				d.setEmail(rs.getString(3));
				d.setNombre(rs.getString(4));
				d.setApellido1(rs.getString(5));
				d.setApellido2(rs.getString(6));
				d.setTutor(rs.getString(7));
				d.setDepto(rs.getString(8));
				d.setTipoUsuario(rs.getString(9));
				d.setEstadoUsuario(rs.getString(10));
				d.setCalle(rs.getString(11));
				d.setNumero(rs.getInt(12));
				d.setCiudad(rs.getString("ciudad"));
				d.setCodigoPostal(rs.getString("codigoPostal"));
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar");
		} finally {
			ConexionJdbc.cerrar(pstm);
			ConexionJdbc.cerrar(rs);
		}
		
		return d;
	}
	
}

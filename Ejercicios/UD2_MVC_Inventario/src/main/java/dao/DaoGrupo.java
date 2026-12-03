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
import pojos.Grupo;

public class DaoGrupo extends DaoGenerico<Grupo, String> {
	
	public void grabar(Grupo g) throws BusinessException {
	
		PreparedStatement pstm = null;
		String sql;
		ResultSet rs;
		Connection con = ConexionJdbc.getConnection();
		
		try {
			sql = "INSERT INTO grupo (idgrupo, nombre) values (?,?)";
			
			pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			
			pstm.setString(1, g.getIdgrupo());
			pstm.setString(2, g.getNombre());
			
			pstm.executeUpdate();
			
			//(opcional) solo si el id es incremental en la bd y quieres saber cual le pone al insertar
			rs = pstm.getGeneratedKeys();
			if(rs.first()) {
				String id = rs.getString(1);
				g.setIdgrupo(id);
				System.out.println("Insertado el departamento --> " +g.getNombre()+ " - con ID --> " +g.getIdgrupo());
			}
			
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("ERROR AL INSERTAR");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		
	}
	
	@Override
	public void borrar(String id) throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "DELETE FROM grupo WHERE idgrupo = ?";
			
			pstm = con.prepareStatement(sql);
			
			pstm.setString(1, id);
	
			pstm.executeUpdate();
			
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("ERROR AL BORRAR");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		
	}
	

	@Override
	public void borrar(Grupo g) throws BusinessException {
		borrar(g.getIdgrupo());
	}
	
	
	@Override
	public Grupo buscarPorId(String id) throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		ResultSet rs;
		Grupo result = null;
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "SELECT * FROM grupo WHERE idgrupo = ?";
			
			pstm = con.prepareStatement(sql);
			
			pstm.setString(1, id);
	
			rs = pstm.executeQuery();
			
			//Construir el Pojo de salida a partir del ResultSet
			if(rs.first()) {
				result = new Grupo();
				
				//Aquí se coge con el rs los nombres de las columnas de la bd
				result.setIdgrupo(rs.getString("idgrupo"));
				result.setNombre(rs.getString("nombre"));
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("ERROR AL CONSULTAR");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		
		return result;
		
	}
	
	@Override
	public List<Grupo> buscarTodos() throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		ResultSet rs;
		List<Grupo> result = new ArrayList<Grupo>();
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "SELECT * FROM grupo";
			
			pstm = con.prepareStatement(sql);
			
			rs = pstm.executeQuery();
			
			//Construir el Pojo de salida a partir del ResultSet
			while(rs.first()) {
				Grupo g = new Grupo();
				
				//Aquí se coge con el rs los nombres de las columnas de la bd
				g.setIdgrupo(rs.getString("idgrupo"));
				g.setNombre(rs.getString("nombre"));
				
				//Aquí se añade todo al ArrayList
				result.add(g);
			}
			
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("ERROR AL CONSULTAR");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		
		return result;
		
	}
	
	
	@Override
	public void grabarOActualizar(Grupo g) throws BusinessException {
		
		if (buscarPorId(g.getIdgrupo()) == null) {
			grabar(g);
		} else {
			actualizar(g);
		}
		
	}
	
	
}

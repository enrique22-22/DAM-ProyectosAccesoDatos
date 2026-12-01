package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.mysql.cj.protocol.Resultset;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Departamento;

public class DaoDepartamento extends DaoGenerico<Departamento, Integer> {

	@Override
	public void grabar(Departamento d) throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		ResultSet rs;
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "INSERT INTO departamento (nombre) values (?)";
			
			pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			
			pstm.setString(1, d.getNombre());
			
			pstm.executeUpdate();
			
			//(opcional) solo si el id es incremental en la bd y quieres saber cual le pone al insertar
			rs = pstm.getGeneratedKeys();
			if(rs.first()) {
				Integer id = rs.getInt(1);
				d.setIddepartamento(id);
				System.out.println("Insertado el departamento --> " +d.getNombre()+ " - con ID --> " +d.getIddepartamento());
			}
			
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("ERROR AL INSERTAR");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		
	}
	
	
	@Override
	public void actualizar(Departamento d) throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "UPDATE departamento SET nombre = ? WHERE iddepartamento = ?";
			
			pstm = con.prepareStatement(sql);
			
			pstm.setString(1, d.getNombre());
			
			pstm.setInt(2, d.getIddepartamento());
			
			pstm.executeUpdate();
			
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("ERROR AL ACTUALIZAR");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		
	}
	
	
	@Override
	public void borrar(Integer id) throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "DELETE FROM departamento WHERE iddepartamento = ?";
			
			pstm = con.prepareStatement(sql);
			
			pstm.setInt(1, id);
	
			pstm.executeUpdate();
			
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("ERROR AL BORRAR");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
		
	}
	
	
	@Override
	public void borrar(Departamento d) throws BusinessException {
		borrar(d.getIddepartamento());
	}
	
	
	@Override
	public Departamento buscarPorId(Integer id) throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		ResultSet rs;
		Departamento result = null;
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "SELECT * FROM departamento WHERE iddepartamento = ?";
			
			pstm = con.prepareStatement(sql);
			
			pstm.setInt(1, id);
	
			rs = pstm.executeQuery();
			
			//Construir el Pojo de salida a partir del ResultSet
			if(rs.first()) {
				result = new Departamento();
				
				//Aquí se coge con el rs los nombres de las columnas de la bd
				result.setIddepartamento(rs.getInt("iddepartamento"));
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
	public List<Departamento> buscarTodos() throws BusinessException {
		
		PreparedStatement pstm = null;
		String sql;
		ResultSet rs;
		List<Departamento> result = new ArrayList<Departamento>();
		Connection con = ConexionJdbc.getConnection();
		
		try {
			
			sql = "SELECT * FROM departamento";
			
			pstm = con.prepareStatement(sql);
			
			rs = pstm.executeQuery();
			
			//Construir el Pojo de salida a partir del ResultSet
			while(rs.first()) {
				Departamento d = new Departamento();
				
				//Aquí se coge con el rs los nombres de las columnas de la bd
				d.setIddepartamento(rs.getInt("iddepartamento"));
				d.setNombre(rs.getString("nombre"));
				
				//Aquí se añade todo al ArrayList
				result.add(d);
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
	public void grabarOActualizar(Departamento d) throws BusinessException {
		
		if (buscarPorId(d.getIddepartamento()) == null) {
			grabar(d);
		} else {
			actualizar(d);
		}
		
	}
	
}

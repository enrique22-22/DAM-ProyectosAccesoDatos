package dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import pojos.Departamento;
import pojos.Usuario;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class DaoDepartamento extends 
DaoGenerico<Departamento, Integer>{

@Override
public void grabar(Departamento d) throws BusinessException
{
	PreparedStatement pstm=null;
	String sql;
	ResultSet rs;
	//Obtengo la conesión a la base de datos
	Connection con=ConexionJdbc.getConnection();
	sql="insert into departamento(nombre)values(?)";
	try {
		pstm=con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
		pstm.setString(1, d.getNombre());
		pstm.executeUpdate();
		//obtener el valor de la clave primaria
		rs=pstm.getGeneratedKeys();
		if (rs.first()){
			Integer id=rs.getInt(1);
			d.setIddepartamento(id);
			System.out.print("Insertado "+d.getNombre()+" "
			+d.getIddepartamento());
		}		
	} catch (SQLException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
		throw new BusinessException("Error al insertar");
	}finally{
	ConexionJdbc.cerrar(pstm);
}

}

@Override
public void actualizar (Departamento d) throws BusinessException
{	
	Connection con=ConexionJdbc.getConnection();
	PreparedStatement pstm= null;
	String sql=null;
	try{
		sql="UPDATE departamento SET nombre=? WHERE iddepartamento=?";
		pstm=con.prepareStatement(sql);
		pstm.setString(1,d.getNombre());
		pstm.setInt(2,d.getIddepartamento());
		pstm.executeUpdate();
	}catch(SQLException e)
	{	e.printStackTrace();
		throw new BusinessException("Error al actualizar");
	}finally{
		ConexionJdbc.cerrar(pstm);
	}}
@Override
public void borrar (Departamento d) throws BusinessException
{
	borrar(d.getIddepartamento());
}
@Override
public void borrar (Integer id) throws BusinessException
{
	Connection con=ConexionJdbc.getConnection();
	PreparedStatement pstm= null;
	String sql=null;
	try{
		sql="DELETE FROM departamento WHERE iddepartamento=?";
		pstm=con.prepareStatement(sql);
		pstm.setInt(1,id);
		if(pstm.executeUpdate()==0)
			throw new BusinessException("el elemento que querias borrar "
					+ "no existe");
		}catch(SQLException e)
	{	e.printStackTrace();
		throw new BusinessException("Error al borrar");
	}finally{
		ConexionJdbc.cerrar(pstm);
	}
}

@Override

public Departamento buscarPorId (Integer id) throws BusinessException{
	Departamento result=null;
	Connection con=ConexionJdbc.getConnection();
	PreparedStatement pstm=null;
	ResultSet rs=null;
	try{
		String sql="SELECT * FROM departamento"
				+ " WHERE iddepartamento=?";
		pstm=con.prepareStatement(sql);
		pstm.setInt(1, id);
		rs= pstm.executeQuery();
		if(rs.first()){
			result=new Departamento();
			result.setIddepartamento(id);
			result.setNombre(rs.getString("nombre"));
		}
	}catch (SQLException e){
		throw new BusinessException("Error al consultar");
	}finally{
		ConexionJdbc.cerrar(rs);
		ConexionJdbc.cerrar(pstm);
	}
	return result;

}

@Override
public List<Departamento>buscarTodos () throws BusinessException
{
	List<Departamento> result=new ArrayList<Departamento>();
	Connection con= ConexionJdbc.getConnection();
	PreparedStatement pstm=null;
	ResultSet rs=null;
	try{
		String sql="SELECT * FROM departamento"
				+ " ORDER BY iddepartamento";
		pstm=con.prepareStatement(sql);
		rs=pstm.executeQuery();
		while(rs.next()){
			Departamento d=new Departamento();
			d.setIddepartamento(rs.getInt(1));
			d.setNombre(rs.getString(2));
			result.add(d);
		}
	}catch(SQLException e){
		throw new BusinessException("Error al consultar");
		
	}finally{
		ConexionJdbc.cerrar(rs);
		ConexionJdbc.cerrar(pstm);
	}
	return result;
}
@Override
public void grabarOActualizar(Departamento d) throws BusinessException {
	if(buscarPorId(d.getIddepartamento())==null) grabar(d);
	else actualizar(d);
}

// OPERACIONES REGLAS DE NEGOCIO
public ArrayList<Usuario> buscarProfesores(String nombre_dept) throws BusinessException {
	ArrayList<Usuario> result = new ArrayList<Usuario>();
	Usuario usu = null;
	// Obtenemos la conexión a la BD que hemos creado en la interfaz
	Connection con = ConexionJdbc.getConnection();
	PreparedStatement pstm = null;
	ResultSet rs = null;
	try {
		String sql = "select u.nombre, apellido1, apellido2 from "
				+ "usuario u join tipousuario t on u.tipo=t.idtipousuario "
				+ "join departamento d on u.departamento=d.iddepartamento "
				+ "where t.nombre='Profesor' and d.nombre=?";
		pstm = con.prepareStatement(sql);
		pstm.setString(1, nombre_dept);
		rs = pstm.executeQuery();
		while (rs.next()) {
			Usuario u = new Usuario();
			u.setNombre(rs.getString(1));
			u.setApellido1(rs.getString(2));
			u.setApellido2(rs.getString(3));
			result.add(u);
		}
	} catch (SQLException e) {
		throw new BusinessException("Error al consultar");

	} finally {
		ConexionJdbc.cerrar(rs);
		ConexionJdbc.cerrar(pstm);
	}
	return result;

}
// filtro de departamento devuelve HasMap<nombre_dept, canti_arti>
//entrdoa id_espacio, id_modelo
public HashMap<String, Integer> filtroDept(Integer espacio, Integer modelo )
		throws BusinessException {
		HashMap<String,Integer> result = new HashMap<String,Integer>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try{
		/*	select departamento.nombre, count(*) from articulo
		 *  join departamento
			on articulo.departamento=departamento.iddepartamento
			where  espacio=? and modelo=?group by departamento.nombre;
			*/
			String sql ="select d.nombre, count(*) "
					+ "from articulo join departamento d "
					+ " on articulo.departamento=d.iddepartamento "
					+ " where true   "
					+ "";	
			if (espacio!=null) sql+=" and espacio=?";
			if(modelo!=null) sql+=" and modelo=? ";
			sql+=" group by d.nombre";
			pstm = con.prepareStatement(sql);
			int numparam=1;
			if (espacio!=null) pstm.setInt(numparam++,espacio);
			if(modelo!=null)pstm.setInt(numparam++,modelo);

			rs = pstm.executeQuery();
			while(rs.next()){
				result.put(rs.getString(1), rs.getInt(2));
			}
			return result;
		} catch (SQLException e){
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally{
			ConexionJdbc.cerrar(pstm);
			ConexionJdbc.cerrar(rs);;
		}
	}
public Integer buscarNombre(String nombre) throws BusinessException 
{// inserta en la tabla departamento
	PreparedStatement pstmt = null;
	String sql = null;
	ResultSet rs=null;
	Integer result=null; //Departamento que recoge la informacion
	//Obtenemos la conexión que ha creado la interfaz utilizando
	//la clase de utilies ConexionJdbc
	try {
	Connection con=ConexionJdbc.getConnection();
	//id es autoincremental no se pone en el insert
	sql="select iddepartamento from departamento where nombre=?";
	pstmt=con.prepareStatement(sql);
	pstmt.setString(1,nombre);
	rs=pstmt.executeQuery();
	if(rs.first())
	{
		result=rs.getInt("iddepartamento");
	}
	}catch(SQLException e) {
		e.printStackTrace();
		throw new BusinessException("Error al actualizar");
	}finally {
		ConexionJdbc.cerrar(pstmt);
	}
	return result;
}
}

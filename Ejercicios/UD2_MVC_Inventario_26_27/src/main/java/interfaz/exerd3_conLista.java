package interfaz;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import dao.DaoArticulo;
import dao.DaoUsuario;
import jdbc.ConexionJdbc;
import pojos.Usuario;

public class exerd3_conLista {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		ConexionJdbc conJdbc=null;
		List<Object[]> result = new ArrayList<Object[]>();
		DaoArticulo daoArticulo2=new DaoArticulo();
	
		try {
			//Conectar a la base datos
			conJdbc=new ConexionJdbc("Configuracion/propiedadesInventario.txt");
			conJdbc.conectar();
			//Crear el departamento
					result=daoArticulo2.listarArticulos_alta_prof();
			for (Object[] object:result){
				System.out.println(object[0]+" "+ object[1]+ " " +object[2]);		
			}			
		}catch(Exception e) {
			e.printStackTrace();
		}finally {
		conJdbc.desconectar();}
	}
	}



package interfaz;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

import pojos.Articulo;
import dao.DaoArticulo;
import jdbc.ConexionJdbc;

public class exer_b2_actualizar_estado {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc=null;
		Articulo art=null;
		DaoArticulo daoArticulo=new DaoArticulo();
		Integer id=49;
		String estado="mantenimiento";
		try {
		//Concetar con la BASE DE DATOS
		conJdbc=new ConexionJdbc("Configuracion/PropiedadesInventario");
		conJdbc.conectar();
		//Transformar la fecha
		
		//Crear pojo
		art=new Articulo();
		art.setIdArticulo(id);
		art.setEstado(estado);	
		daoArticulo=new DaoArticulo();
		daoArticulo.actualizar_estado(art);
		}catch (Exception e) {
			e.printStackTrace();	
		}finally {
			conJdbc.desconectar();
		}

	}


	}



package interfaz;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

import pojos.Articulo;
import dao.DaoArticulo;
import jdbc.ConexionJdbc;

public class exer_b3_DarBaja_articulo_fecha_baja {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc=null;
		Articulo art=null;
		DaoArticulo daoArticulo=null;
		Integer id=2000;
		String sfecha_baja="2020-11-07";
		Date fecha_baja=null;
		Integer usuario_baja=481;
		try {
		//Concetar con la BASE DE DATOS
		conJdbc=new ConexionJdbc("Configuracion/PropiedadesInventario");
		conJdbc.conectar();
		//Transformar la fecha
		SimpleDateFormat  sf= new SimpleDateFormat("yyyy-MM-dd");
		fecha_baja = sf.parse(sfecha_baja);
		//Crear pojo
		art=new Articulo();
		art.setIdArticulo(id);
		art.setUsuariobaja(usuario_baja);
		art.setFechabaja(fecha_baja);		
		daoArticulo=new DaoArticulo();
		daoArticulo.dar_baja(art);
		}catch (Exception e) {
			e.printStackTrace();	
		}finally {
			conJdbc.desconectar();
		}

	}


	}



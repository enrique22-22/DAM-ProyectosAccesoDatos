package interfaz;

import java.util.Scanner;

import dao.DaoGrupo;
import jdbc.ConexionJdbc;
import pojos.Grupo;

public class insertar_Grupo {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//Variables necesarias para el programa
		ConexionJdbc conJdbc = null;
		Grupo grup = null;
		DaoGrupo daoGrupo = null;
		String nombre = null;
		String id = null;
		Scanner sc = new Scanner(System.in);
		
		//Pedir datos de entrada al usuario	
		System.out.print("Introduce el id del grupo: ");
		id = sc.next();
		
		System.out.print("Introduce el nombre del grupo: ");
		nombre = sc.next();

		try {
			
			//Conectar con la base de datos
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			System.out.println("Conectado");
			
			//Crear un Pojo departamento con la información del usuario
			grup = new Grupo(id, nombre);
			
			//Ahora se llama al método dao de la función grabar
			daoGrupo = new DaoGrupo();
			daoGrupo.grabar(grup);
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			conJdbc.desconectar();
		}
		
	}

}

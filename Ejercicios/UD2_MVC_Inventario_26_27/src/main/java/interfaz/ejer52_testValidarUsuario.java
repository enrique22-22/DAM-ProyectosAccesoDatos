package interfaz;

import java.util.Scanner;

import dao.DaoUsuario;
import jdbc.ConexionJdbc;

public class ejer52_testValidarUsuario {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		ConexionJdbc conJdbc=null;
		//entrada
		String nombre_usu, passwd=null;
		Boolean valido=true;
		DaoUsuario daoUsuario=new DaoUsuario();
		
		// Pedir datos de nuevo departamento al usuario
		Scanner tec=new Scanner(System.in);
		System.out.print("Nombre del usuario (username):");
		nombre_usu=tec.nextLine();

		System.out.print("Password:");
		passwd=tec.nextLine();
		
		try {
		//Concetar con la BASE DE DATOS
			conJdbc=new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			 valido=daoUsuario.testUsuario(nombre_usu,passwd);
			 
			 //salida
			 if (valido==true) System.out.print("Usuario correcto");
			 else System.out.print("Usuario incorrecto");
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			conJdbc.desconectar();
		}
	 }
				
	}



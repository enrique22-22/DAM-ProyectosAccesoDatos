package interfaz;

import java.util.Scanner;
import dao.DaoUsuario;
import jdbc.ConexionJdbc;
import pojos.Usuario;

public class ejer5_2_testValidarUsuario {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		//Variables necesarias para el programa
		ConexionJdbc conJdbc = null;
		Usuario us = null;
		DaoUsuario daoUsuario = null;
		String nombre = null;
		String password = null;
		Boolean valido = false;
		Scanner sc = new Scanner(System.in);

		//Pedir datos de entrada al usuario
		System.out.print("Introduce el nombre del usuario (username): ");
		nombre = sc.next();
		
		System.out.print("Introduce la contraseña del usuario: ");
		password = sc.next();
		
		try {
			
			//Conectar con la base de datos
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			System.out.println("Conectado");
		
			daoUsuario = new DaoUsuario();
			
			valido = daoUsuario.testUsuario(nombre, password);
			
			if (valido == true) {
				System.out.println("Usuario correcto");
				
			} else {
				System.out.println("Usuario incorrecto");
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			conJdbc.desconectar();
		}
		
		
	}

}

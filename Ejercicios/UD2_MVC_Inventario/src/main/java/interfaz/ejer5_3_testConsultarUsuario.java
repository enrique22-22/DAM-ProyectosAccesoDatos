package interfaz;

import java.util.Scanner;

import dao.DaoUsuario;
import jdbc.ConexionJdbc;
import pojos.Usuario;

public class ejer5_3_testConsultarUsuario {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//Variables necesarias para el programa
		ConexionJdbc conJdbc = null;
		Usuario us = null;
		DaoUsuario daoUsuario = null;
		Integer idUsuario = null;
		String nombreDG = null;
		Scanner sc = new Scanner(System.in);
		
		System.out.print("Introduce el id el usuario: ");
		idUsuario = sc.nextInt();

		try {
			
			//Conectar con la base de datos
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			System.out.println("Conectado");
		
			daoUsuario = new DaoUsuario();
			
			nombreDG = daoUsuario.buscarDepartGrupo(idUsuario);
				
			if (nombreDG != null) {
				System.out.println("El usuario pertenece a " +nombreDG);
				
			} 
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			conJdbc.desconectar();
		}
		
		
	}

}

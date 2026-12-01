package interfaz;

import java.util.Scanner;

import dao.DaoDepartamento;
import jdbc.ConexionJdbc;
import pojos.Departamento;

public class borrar_Departamento {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//Variables necesarias para el programa
		ConexionJdbc conJdbc = null;
		Departamento dep = null;
		DaoDepartamento daoDepartamento = null;
		Integer id = null;
		Scanner sc = new Scanner(System.in);
		
		//Pedir datos de entrada al usuario
		System.out.print("Introduce el id del departamento a borrar: ");
		id = sc.nextInt();
		
		try {
			
			//Conectar con la base de datos
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			System.out.println("Conectado");
			
			//Ahora se llama al método dao de la función borrar
			daoDepartamento = new DaoDepartamento();
			daoDepartamento.borrar(id);
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			conJdbc.desconectar();
		}
		
	}

}

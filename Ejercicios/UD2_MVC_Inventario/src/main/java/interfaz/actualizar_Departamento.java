package interfaz;

import java.util.Scanner;

import dao.DaoDepartamento;
import jdbc.ConexionJdbc;
import pojos.Departamento;

public class actualizar_Departamento {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//Variables necesarias para el programa
		ConexionJdbc conJdbc = null;
		Departamento dep = null;
		DaoDepartamento daoDepartamento = null;
		String nombre = null;
		Integer id = null;
		Scanner sc = new Scanner(System.in);
		
		//Pedir datos de entrada al usuario
		System.out.print("Introduce el nuevo nombre del departamento: ");
		nombre = sc.next();
		
		System.out.print("Introduce el id del departamento: ");
		id = sc.nextInt();
		
		try {
			
			//Conectar con la base de datos
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			System.out.println("Conectado");
;			
			//Crear un Pojo departamento con la información del usuario
			dep = new Departamento(id, nombre);
			
			//Ahora se llama al método dao de la función actualizar
			daoDepartamento = new DaoDepartamento();
			daoDepartamento.actualizar(dep);
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			conJdbc.desconectar();
		}
		
	}

}

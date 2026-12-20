package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import dao.DaoPelicula;
import jdbc.ConexionJdbc;
import pojos.Pelicula;

public class grabar_pelicula {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Pelicula p = null;
		DaoPelicula daoPelicula = null;
		String codigo = null;
		String titulo = null;
		String director = null;
		Integer duracionMin = null;
		LocalDateTime fechaAlta = null;
		
		String duracion = null;
		String fecha = null;
		
		Scanner sc = new Scanner(System.in);
		
		System.out.print("Introduce el codigo de la película: ");
		codigo = sc.nextLine().trim();

		if (codigo.isEmpty()) {
			System.out.println("Error: El Código es obligatorio.");
			return;
		}
		
		System.out.print("Introduce el título de la película: ");
		titulo = sc.nextLine().trim();
		
		if (titulo.isEmpty()) {
			System.out.println("Error: El título es obligatorio.");
			return;
		}
		
		System.out.print("Introduce el director de la película: ");
		director = sc.nextLine().trim();
		
		if (director.isEmpty()) {
			System.out.println("Error: El director es obligatorio.");
			return;
		}
		
		System.out.println("Introduce la duración mínima de la película: ");
		duracion = sc.nextLine().trim();
		
		if (duracion.isEmpty()) {
			System.out.println("Error: La duración es obligatoria.");
			return;
		}
		
		try {
		    duracionMin = Integer.valueOf(duracion);
		} catch (NumberFormatException e) {
		    System.out.println("Error: La duración debe ser un número entero.");
		    return;
		}
		
		if (duracionMin <= 0) {
			System.out.println("Error: La duración debe ser mayor que 0.");
			return;
		}
		
		System.out.print("Introduce la fecha de alta dd/MM/yyyy HH:mm (Enter = ahora): ");
		fecha = sc.nextLine().trim();

		if (fecha.isEmpty()) {
			fechaAlta = LocalDateTime.now();
		} else {
			try {
				DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
				fechaAlta = LocalDateTime.parse(fecha, formato);
			} catch (DateTimeParseException e) {
				System.out.println("Error: Formato de fecha incorrecto (usa dd/MM/yyyy HH:mm).");
				sc.close();
				return;
			}
		}
		
		try {
			//Concetar con la BASE DE DATOS
			conJdbc=new ConexionJdbc("Configuracion/PropiedadesVideoclub");
			conJdbc.conectar();
			System.out.println("Conectado");

			daoPelicula = new DaoPelicula();
			
			//Evitamos duplicar clave primaria antes de insertar
			if (daoPelicula.buscarPorId(codigo) != null) {
				System.out.println("Error: Ya existe una película con el código " + codigo);
			
			} else {
				Pelicula pel = new Pelicula(codigo, titulo, director, duracionMin, fechaAlta);
				daoPelicula.grabar(pel);
				System.out.println("Película guardada correctamente: " + pel);
			}
			
			}catch (Exception e) {
				e.printStackTrace();
			}finally {
				conJdbc.desconectar();
			}
		}
		
}



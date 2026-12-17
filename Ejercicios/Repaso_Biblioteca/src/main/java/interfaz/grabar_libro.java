package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import dao.DaoLibro;
import jdbc.ConexionJdbc;
import pojos.Libro;

public class grabar_libro {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Libro l = null;
		DaoLibro daoLibro = null;
		String isbn = null;	
		String titulo = null;
		String autor = null;
		String paginas = null;
		Integer numPaginas = null;
		String fecha = null;
		LocalDateTime fechaAlta = null;
		// TODO Auto-generated method stub	
		
		// Pedir datos de nuevo libro al usuario
		Scanner sc = new Scanner(System.in);
		
		System.out.print("Introduce el isbn del libro: ");
		isbn = sc.nextLine();
		
		if (isbn.isEmpty()) {
			System.out.println("Error: El ISBN es obligatorio.");
			return;
		}
		
		System.out.print("Introduce el título del libro: ");
		titulo = sc.nextLine();
		
		System.out.print("Introduce el autor del libro: ");
		autor = sc.nextLine();
		
		// numPaginas admite NULL en BD: Enter = null
		System.out.println("Introduce el número de páginas (Enter = null): ");
		paginas = sc.nextLine();
		
		if (!paginas.isEmpty()) {
			numPaginas = Integer.valueOf(paginas);
		}
		
		// fechaAlta es DATETIME y admite NULL: Enter = fecha y hora actual (o cambia a null si quieres probarlo)
		System.out.print("Introduce la fecha de alta dd/MM/yyyy HH:mm (Enter = ahora): ");
		fecha = sc.nextLine();
		
		if (!fecha.isEmpty()) {
			DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
			fechaAlta = LocalDateTime.parse(fecha, formato);
			
		} else {
			fechaAlta = LocalDateTime.now();
		}
		
		try {
			//Concetar con la BASE DE DATOS
			conJdbc=new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();
			System.out.println("Conectado");

			daoLibro = new DaoLibro();
			
			//Evitamos duplicar clave primaria antes de insertar
			if (daoLibro.buscarPorId(isbn) != null) {
				System.out.println("Error: Ya existe un libro con el ISBN " + isbn);
			
			} else {
				Libro lib = new Libro(isbn, titulo, autor, numPaginas, fechaAlta);
				daoLibro.grabar(lib);
				System.out.println("Libro guardado correctamente: " + lib);
			}
			
			}catch (Exception e) {
				e.printStackTrace();
			}finally {
				conJdbc.desconectar();
			}
		}

}

package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import dao.DaoLibro;
import jdbc.ConexionJdbc;
import pojos.Libro;

//--- Si usas DATE con LocalDate ---
//import java.time.LocalDate; // DateTimeFormatter ya lo tienes importado

//--- Si usas DATE antiguo con java.util.Date ---
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.util.Date; // En la interfaz también es java.util.Date

/* =========================================================================
   SI EL ENUNCIADO DICE: "Escribe un programa que pida por teclado los datos
   de un nuevo [registro] y lo inserte/guarde en la base de datos"
   - E (Entradas): cada campo que el enunciado pida (distinguir obligatorios,
     opcionales/NULL y fijos que NO se piden).
   - R (Reglas):
       * "obligatorio" -> if (campo.isEmpty()) avisar y return.
       * "opcional / puede dejarse vacío / NULL" -> si pulsa Enter se queda en null.
       * "PK manual" -> comprobar buscarPorId != null antes de grabar.
       * "PK AUTO_INCREMENT" -> NO pedirla por Scanner y pasar null al constructor.
       * "el usuario introduce el NOMBRE de otra tabla (FK)" -> llamar a buscarIdPorNombre().
   - S (Salida): mensaje de éxito mostrando el objeto (o mensaje de error claro).
   ========================================================================= */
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
		
		// String precioTxt = null;
		// Double precio = null;     // Opción 1: si en el POJO usas Double (DOUBLE / FLOAT / DECIMAL)
		// BigDecimal precio = null; // Opción 2: si en el POJO usas BigDecimal
		
		// LocalDate fechaAlta = null; // [SI EN EL .SQL ES DATE con LocalDate]
		// Date fechaAlta = null; // [SI EN EL POJO ES java.util.Date]
		// TODO Auto-generated method stub	
		
		// Pedir datos de nuevo libro al usuario
		Scanner sc = new Scanner(System.in);
		
		// [SI ES AUTO_INCREMENT]: borrar este bloque de pedir PK y pasar null al constructor
		System.out.print("Introduce el isbn del libro: ");
		isbn = sc.nextLine(); // [OJO]: mejor sc.nextLine().trim() para evitar espacios sueltos
		
		// [SI DICE "es obligatorio / no puede quedar vacío"]:
		if (isbn.isEmpty()) {
			System.out.println("Error: El ISBN es obligatorio.");
			return;
		}
		
		System.out.print("Introduce el título del libro: ");
		titulo = sc.nextLine();
		
		System.out.print("Introduce el autor del libro: ");
		autor = sc.nextLine();
		
		// [SI DICE "opcional" O EN EL .SQL ADMITE NULL]: leer como String y convertir solo si no está vacío
		// numPaginas admite NULL en BD: Enter = null
		System.out.println("Introduce el número de páginas (Enter = null): ");
		paginas = sc.nextLine();
		
		if (!paginas.isEmpty()) {
			// [OJO]: si pueden meter letras, envolver en try/catch (NumberFormatException e)
			numPaginas = Integer.valueOf(paginas);
		}
		
		// [SI DICE "la fecha de alta es la actual / hoy"]: NO pedirla por Scanner, hacer fechaAlta = LocalDateTime.now(); (o LocalDate.now())
		// fechaAlta es DATETIME y admite NULL: Enter = fecha y hora actual (o cambia a null si quieres probarlo)
		System.out.print("Introduce la fecha de alta dd/MM/yyyy HH:mm (Enter = ahora): ");
		fecha = sc.nextLine();
		
		if (!fecha.isEmpty()) {
			// [OJO]: si pueden equivocarse de formato, capturar DateTimeParseException
			DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
			fechaAlta = LocalDateTime.parse(fecha, formato);
			
		} else {
			fechaAlta = LocalDateTime.now();
		}
		
		
		// --- Opción 1: Si es DATE con LocalDate (solo quitas HH:mm) ---
		// System.out.print("Introduce la fecha de alta dd/MM/yyyy (Enter = hoy): ");
		// fecha = sc.nextLine().trim();
		// if (!fecha.isEmpty()) {
		//     DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		//     fechaAlta = LocalDate.parse(fecha, formato);
		// } else {
		//     fechaAlta = LocalDate.now();
		// }

		// --- Opción 2: Si es DATE antiguo con java.util.Date ---
		// System.out.print("Introduce la fecha de alta dd/MM/yyyy (Enter = hoy): ");
		// fecha = sc.nextLine().trim();
		// if (!fecha.isEmpty()) {
		//     SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
		//     formato.setLenient(false); // Evita que acepte fechas imposibles como 32/01/2026
		//     try {
		//         fechaAlta = formato.parse(fecha); // Obliga a usar try/catch (ParseException)
		//     } catch (ParseException e) {
		//         System.out.println("Error: Formato de fecha incorrecto (usa dd/MM/yyyy).");
		//         sc.close();
		//         return;
		//     }
		// } else {
		//     fechaAlta = new Date();
		// }
		
		// -----------------------------------------------------------------------------------------------------------
		
		// --- Opción 1: Double (si admite NULL: Enter = null) ---
		// System.out.print("Introduce el precio (Enter = null): ");
		// precioTxt = sc.nextLine().trim().replace(",", "."); // Acepta tanto 12.50 como 12,50
		// if (!precioTxt.isEmpty()) {
		// try {
		// precio = Double.valueOf(precioTxt);
	         // [SI DICE "mayor que 0" / "no negativo"]:
	         // if (precio <= 0) {
	         //     System.out.println("Error: El precio debe ser mayor que 0.");
	         //     sc.close();
	         //     return;
	         // }
	     // } catch (NumberFormatException e) {
		        // System.out.println("Error: El precio debe ser un número válido.");
		         //sc.close();
		         //return;
		     //}
		// }
		// [SI EN EL .SQL ES NOT NULL / OBLIGATORIO]: añade este else al if anterior:
		// else {
	    //     System.out.println("Error: El precio es obligatorio.");
		//     sc.close();
		//     return;
		// }
		
		
		
		// --- Opción 2: BigDecimal (si admite NULL: Enter = null) ---
		// System.out.print("Introduce el precio (Enter = null): ");
		// precioTxt = sc.nextLine().trim().replace(",", ".");
		// if (!precioTxt.isEmpty()) {
		// try {
	       //  precio = new BigDecimal(precioTxt);
	         // [SI DICE "mayor que 0" / "no negativo"]:
	         // if (precio.compareTo(BigDecimal.ZERO) <= 0) {
	         //     System.out.println("Error: El precio debe ser mayor que 0.");
	         //     sc.close();
	         //     return;
		// }
	//  } catch (NumberFormatException e) {
	       //  System.out.println("Error: El precio debe ser un número válido.");
	       //  sc.close();
	       //  return;
   //   }
		// }
		// [SI EN EL .SQL ES NOT NULL / OBLIGATORIO]: añade este else al if anterior:
		// else {
		     // System.out.println("Error: El precio es obligatorio.");
		     // sc.close();
		     // return;
		// }
		
		try {
			// [OJO]: respetar mayúsculas y extensión exacta del fichero dentro de Configuracion/
			//Concetar con la BASE DE DATOS
			conJdbc=new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();
			System.out.println("Conectado");

			daoLibro = new DaoLibro();
			
			// [SI PIDE INTRODUCIR EL NOMBRE DE OTRA TABLA (ej. departamento) EN VEZ DEL ID]:
			// Integer idDept = new DaoDepartamento().buscarIdPorNombre(nombreDept);
			// if (idDept == null) { System.out.println("Error: No existe ese departamento."); return; }
			
			// [SI LA PK ES MANUAL]: evitamos duplicar clave primaria antes de insertar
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
				// [OJO]: proteger con if (conJdbc != null) y añadir sc.close();
				conJdbc.desconectar();
			}
		}

}
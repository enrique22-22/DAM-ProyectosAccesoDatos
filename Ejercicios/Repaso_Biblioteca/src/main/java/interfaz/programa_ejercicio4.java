package interfaz;

import java.util.List;
import java.util.Scanner;

import dao.DaoLibro;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

/* =========================================================================
   SI EL ENUNCIADO DICE: "Obtener / listar [datos] filtrando por A y B,
   o por uno de los dos valores, o por ninguno (mostrar todos)"
   - E (Entradas): cada filtro opcional por Scanner (Enter = "" o null).
   - R (Reglas):
       * NO bloquear con return si el usuario pulsa Enter (es opcional).
       * Si un filtro es numérico -> String -> Integer (null si vacío) + catch NumberFormatException.
       * Si un filtro es fecha -> String -> LocalDate (null si vacío) + catch DateTimeParseException.
       * [SI DICE "cuántos por cada..." (sin filtros)]: quitar el Scanner y llamar directo al DAO.
       * [SI DICE "entre dos fechas"]: leer desde y hasta, validar if (desde.isAfter(hasta)) return;.
   - S (Salida): recorrer lista e imprimir, o avisar si lista.isEmpty().
   ========================================================================= */
public class programa_ejercicio4 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);
		
		try {
			// [SI DICE "opcional / o ninguno / mostrar todos"]: siempre .trim() y explicar "(Enter = todos)"
			System.out.print("Introduce el login del usuario (Enter = todos): ");
			String userLog = sc.nextLine().trim();

			// [SI HAY UN FILTRO ENUM]: indicar las opciones válidas en el mensaje
			System.out.print("Introduce el tipo de operación [RESERVA/PRESTAMO/DEPOSITO] (Enter = todos): ");
			String tipoOperacion = sc.nextLine().trim();
			
			// [SI HAY UN FILTRO Integer (ej. precioMax, departamento)]:
			// String numTxt = sc.nextLine().trim();
			// Integer num = numTxt.isEmpty() ? null : Integer.valueOf(numTxt);  (añadir catch NumberFormatException)

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();

			// [SI EL DAO DEVUELVE List<POJO>]: for (Libro l : lista) System.out.println(l.getIsbn() + " | " + ...);
			// [SI EL DAO DEVUELVE List<Object[]>]: for (Object[] f : lista) System.out.println(f[0] + " | " + f[1] + " | " + f[2]);
			List<String> lista = new DaoLibro().ejer3(userLog, tipoOperacion);

			// [SI NO HAY COINCIDENCIAS]: avisar en lugar de dejar la pantalla en blanco
			if (lista.isEmpty()) {
				System.out.println("No hay usuarios que coincidan con esos filtros.");
			} else {
				for (String linea : lista) {
					System.out.println(linea);
				}
			}

		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
			// [OJO]: añadir sc.close();
		}
	}
}

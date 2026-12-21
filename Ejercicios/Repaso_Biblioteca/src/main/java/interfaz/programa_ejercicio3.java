package interfaz;

import java.util.List;
import java.util.Scanner;

import dao.DaoLibro;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

/* =========================================================================
   SI EL ENUNCIADO DICE: "Obtener / listar [datos] filtrando por A y B,
   o por uno de los dos valores, o por ninguno (mostrar todos)"
   - E (Entradas): los filtros opcionales por teclado (Enter = "").
   - R (Reglas): no cortar con return si el usuario pulsa Enter; usar .trim()
     y pasar los filtros tal cual al método del DAO.
   - S (Salida): imprimir la lista recibida o avisar si está vacía.
   ========================================================================= */
public class programa_ejercicio3 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);
		
		try {
			// [SI DICE "opcional / o por ninguno / mostrar todos"]: siempre .trim() e indicar "(Enter = todos)"
			System.out.print("Introduce el login del usuario (Enter = todos): ");
			String userLog = sc.nextLine().trim();

			// [SI HAY UN FILTRO ENUM]: indicar las opciones válidas en el mensaje
			System.out.print("Introduce el tipo de operación [RESERVA/PRESTAMO/DEPOSITO] (Enter = todos): ");
			String tipoOperacion = sc.nextLine().trim();

			// [OJO]: respetar mayúsculas y extensión exacta del archivo en Configuracion/
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();

			// [LLAMADA AL DAO]: recibe los filtros ("" = sin filtrar) y devuelve la lista
			List<String> lista = new DaoLibro().ejer3(userLog, tipoOperacion);

			// [SI NO HAY RESULTADOS]: avisar en lugar de dejar la pantalla en blanco
			if (lista.isEmpty()) {
				// [OJO]: adaptar el texto a lo que estés listando
				System.out.println("No hay usuarios que coincidan con esos filtros.");
			} else {
				// [SALIDA]: recorrer e imprimir cada línea devuelta
				for (String linea : lista) {
					System.out.println(linea);
				}
			}

		// [AQUÍ CAEN LOS throw new BusinessException(...) DEL DAO]
		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			// [CIERRE]: desconectar siempre si la conexión se llegó a crear
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}
	}

}
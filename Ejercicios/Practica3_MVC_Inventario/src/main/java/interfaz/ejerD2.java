package interfaz;

import java.time.LocalDate; 
import java.time.format.DateTimeParseException; 
import java.util.List;
import java.util.Scanner;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class ejerD2 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Scanner tec = new Scanner(System.in);

		try {
			// 2. Pedimos el departamento como texto (String) para permitir dejarlo vacío con Enter
			System.out.print("Departamento (Enter = todos): ");
			String sd = tec.nextLine().trim();
			Integer departamento = null;
			if (!sd.isEmpty()) {
				// Si el usuario escribió un número, lo convertimos a Integer
				departamento = Integer.valueOf(sd);
			}

			// 3. Pedimos la fecha de alta también como texto para permitir dejarla vacía (null).
			//    El formato estándar ISO de MySQL y LocalDate es yyyy-MM-dd (ej: 2026-05-14)
			System.out.print("Fecha de alta yyyy-MM-dd (Enter = todas): ");
			String sf = tec.nextLine().trim();
			LocalDate fechaAlta = null;
			if (!sf.isEmpty()) {
				// LocalDate.parse() convierte directamente cadenas "yyyy-MM-dd" sin necesitar DateTimeFormatter
				fechaAlta = LocalDate.parse(sf);
			}

			// 4. Abrimos la conexión con MySQL justo antes de consultar el DAO
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			// 5. Llamamos a informeD2 pasándole ambos filtros (cada uno puede llevar valor o ir a null)
			List<String> lista = new DaoArticulo().informeD2(departamento, fechaAlta);

			// 6. Mostramos los resultados por consola
			if (lista.isEmpty()) {
				System.out.println("No hay artículos que coincidan con esos filtros.");
			} else {
				System.out.println("ID | Núm. Serie | Descripción del modelo");
				// Como informeD2 ya nos devuelve cada fila montada como String, la imprimimos directa
				for (String linea : lista) {
					System.out.println(linea);
				}
			}

		} catch (NumberFormatException e) {
			// 7. Salta si en 'Departamento' se introduce texto en lugar de un número entero
			System.out.println("Error: El departamento debe ser un número entero.");
		} catch (DateTimeParseException e) {
			// 8. Salta si en 'Fecha de alta' no se respeta el formato yyyy-MM-dd (o se pone un día imposible como mes 13)
			System.out.println("Error: Formato de fecha incorrecto. Debe ser yyyy-MM-dd (ej: 2026-05-14).");
		} catch (BusinessException e) {
			// 9. Captura cualquier error SQL o de negocio lanzado desde DaoArticulo
			System.out.println(e.getMessage());
		} finally {
			// 10. Cerramos siempre la conexión con MySQL si llegó a abrirse
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}

	}

}

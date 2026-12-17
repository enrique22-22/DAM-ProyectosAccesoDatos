package interfaz;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import dao.DaoSalida;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class ejerD4 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		// 1. Declaramos la conexión fuera del try para garantizar su cierre en el finally
				ConexionJdbc conJdbc = null;
				Scanner tec = new Scanner(System.in);

				try {
					// 2. Pedimos las dos fechas límite obligatorias en formato ISO (yyyy-MM-dd)
					System.out.print("Fecha de inicio (yyyy-MM-dd): ");
					String strInicio = tec.nextLine().trim();
					LocalDate fechaInicio = LocalDate.parse(strInicio);

					System.out.print("Fecha de fin (yyyy-MM-dd): ");
					String strFin = tec.nextLine().trim();
					LocalDate fechaFin = LocalDate.parse(strFin);

					// 3. Validación previa de lógica: comprobamos que el rango sea coherente
					//    antes de abrir conexión innecesaria con MySQL
					if (fechaFin.isBefore(fechaInicio)) {
						System.out.println("Error: La fecha de fin no puede ser anterior a la fecha de inicio.");
					} else {
						// 4. Abrimos la conexión con MySQL
						conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
						conJdbc.conectar();

						// 5. Llamamos al método buscar_fechas() de DaoSalida pasándole el rango
						List<String> lista = new DaoSalida().buscar_fechas(fechaInicio, fechaFin);

						// 6. Mostramos los resultados por consola
						if (lista.isEmpty()) {
							System.out.println("No hay usuarios con préstamos registrados entre esas fechas.");
						} else {
							System.out.println("Usuario | Grupo o Departamento");
							// Recorremos cada línea ya formateada desde el DAO y la imprimimos
							for (String linea : lista) {
								System.out.println(linea);
							}
						}
					}

				} catch (DateTimeParseException e) {
					// 7. Salta si alguna de las dos fechas no cumple el formato yyyy-MM-dd
					System.out.println("Error: Formato de fecha incorrecto. Usa exactamente yyyy-MM-dd (ej: 2026-12-01).");
				} catch (BusinessException e) {
					// 8. Captura cualquier error SQL o de negocio lanzado desde DaoSalida
					System.out.println(e.getMessage());
				} finally {
					// 9. Cerramos siempre la conexión con MySQL si llegó a abrirse
					if (conJdbc != null) {
						conJdbc.desconectar();
					}
				}
			}

}

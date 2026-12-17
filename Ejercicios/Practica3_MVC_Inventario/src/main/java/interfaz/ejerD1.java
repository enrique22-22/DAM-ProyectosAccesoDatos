package interfaz;

import java.util.List;
import java.util.Scanner;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Articulo;

public class ejerD1 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		// 1. Declaramos la conexión fuera del try para poder cerrarla siempre en el finally
				ConexionJdbc conJdbc = null;
				Scanner tec = new Scanner(System.in);

				try {
					// 2. Pedimos el departamento como texto (String) en lugar de nextInt().
					//    Así permitimos que el usuario pulse Enter directamente para dejarlo vacío (null)
					System.out.print("Departamento (Enter = todos): ");
					String sd = tec.nextLine().trim();
					Integer departamento = null;
					if (!sd.isEmpty()) {
						// Si escribió algo, lo convertimos de String a Integer
						departamento = Integer.valueOf(sd);
					}

					// 3. Hacemos exactamente lo mismo para el espacio: vacío = null, texto = Integer
					System.out.print("Espacio (Enter = todos): ");
					String se = tec.nextLine().trim();
					Integer espacio = null;
					if (!se.isEmpty()) {
						espacio = Integer.valueOf(se);
					}

					// 4. Abrimos la conexión con MySQL antes de llamar al DAO
					conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
					conJdbc.conectar();

					// 5. Llamamos a informeD1 pasándole los dos filtros (pueden ir con número o a null)
					List<Articulo> lista = new DaoArticulo().informeD1(departamento, espacio);

					// 6. Comprobamos si la consulta ha devuelto resultados o viene vacía
					if (lista.isEmpty()) {
						System.out.println("No hay artículos con esos filtros.");
					} else {
						System.out.println("ID | Núm. Serie | Estado");
						// Recorremos cada POJO Articulo de la lista e imprimimos solo los 3 campos pedidos
						for (Articulo a : lista) {
							System.out.println(a.getIdArticulo() + " | " + a.getNumserie() + " | " + a.getEstado());
						}
					}

				} catch (NumberFormatException e) {
					// 7. Salta si el usuario escribe letras (ej: "abc") en vez de un número o Enter
					System.out.println("Error: El departamento y el espacio deben ser valores numéricos.");
				} catch (BusinessException e) {
					// 8. Captura cualquier error SQL o de negocio lanzado desde DaoArticulo
					System.out.println(e.getMessage());
				} finally {
					// 9. Cerramos siempre la conexión con MySQL si llegó a abrirse
					if (conJdbc != null) {
						conJdbc.desconectar();
					}
				}

	}

}

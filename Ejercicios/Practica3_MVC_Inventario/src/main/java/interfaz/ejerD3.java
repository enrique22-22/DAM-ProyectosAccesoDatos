package interfaz;

import java.util.List;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class ejerD3 {
	public static void main(String[] args) {
		// 1. Declaramos la conexión fuera del try para que sea visible en el bloque finally
		ConexionJdbc conJdbc = null;

		try {
			// 2. Abrimos la conexión con MySQL ANTES de llamar al método del DAO
			//    (Aquí no usamos Scanner porque el enunciado d3 no pide ningún filtro por teclado)
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			// 3. Llamamos al método cont_articulos() de DaoArticulo, que nos devuelve
			//    cada fila ya formateada como String ("Profesor | Departamento | Total")
			List<String> lista = new DaoArticulo().cont_articulos();

			// 4. Comprobamos si la consulta ha devuelto algún registro
			if (lista.isEmpty()) {
				System.out.println("Ningún profesor ha dado de alta artículos.");
			} else {
				// Imprimimos una cabecera visual para entender cada columna
				System.out.println("Profesor | Departamento | Artículos dados de alta");
				// Recorremos la lista e imprimimos cada línea directamente
				for (String linea : lista) {
					System.out.println(linea);
				}
			}

		} catch (BusinessException e) {
			// 5. Capturamos cualquier error SQL o de negocio lanzado desde DaoArticulo
			System.out.println(e.getMessage());
		} finally {
			// 6. Cerramos siempre la conexión con MySQL si llegó a abrirse correctamente
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}
	}

}

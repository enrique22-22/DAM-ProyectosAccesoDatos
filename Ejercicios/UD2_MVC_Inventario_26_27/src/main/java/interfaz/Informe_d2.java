package interfaz;

import java.util.List;
import java.util.Scanner;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

// d2. id, numserie y descripcion del modelo filtrando por departamento y/o fecha de alta
public class Informe_d2 {

	public static void main(String[] args) {
		ConexionJdbc conJdbc = null;
		Integer departamento;
		java.sql.Date fechaalta;

		Scanner tec = new Scanner(System.in);
		try {
			System.out.print("Departamento (Enter = todos): ");
			String linea = tec.nextLine().trim();
			if (linea.isEmpty()) {
				departamento = null;
			} else {
				departamento = Integer.valueOf(linea);
			}

			System.out.print("Fecha de alta yyyy-MM-dd (Enter = todas): ");
			linea = tec.nextLine().trim();
			if (linea.isEmpty()) {
				fechaalta = null;
			} else {
				fechaalta = java.sql.Date.valueOf(linea);
			}

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			DaoArticulo daoArticulo = new DaoArticulo();
			List<Object[]> lista_art = daoArticulo.listar_filtro_dept_fecha(departamento, fechaalta);
			if (lista_art.isEmpty()) {
				System.out.println("No hay artículos con esos filtros");
			}
			for (Object[] obj : lista_art) {
				System.out.println(obj[0] + " | " + obj[1] + " | " + obj[2]);
			}
		} catch (NumberFormatException e) {
			System.out.println("El departamento debe ser un número");
		} catch (IllegalArgumentException e) {
			System.out.println("La fecha debe tener el formato yyyy-MM-dd");
		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) conJdbc.desconectar();
		}
	}
}

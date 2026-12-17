package interfaz;

import java.util.List;
import java.util.Scanner;

import pojos.Articulo;
import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

// d1. id, numserie y estado de los articulos filtrando por departamento y/o espacio
public class exerd1_filtro {

	public static void main(String[] args) {
		ConexionJdbc conJdbc = null;
		Integer departamento;
		Integer espacio;

		Scanner tec = new Scanner(System.in);
		try {
			System.out.print("Departamento (Enter = todos): ");
			String linea = tec.nextLine().trim();
			if (linea.isEmpty()) {
			    departamento = null;
			} else {
			    departamento = Integer.valueOf(linea);
			}

			System.out.print("Espacio (Enter = todos): ");
			linea = tec.nextLine().trim();
			if (linea.isEmpty()) {
			    espacio = null;
			} else {
			    espacio = Integer.valueOf(linea);
			}
			

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			DaoArticulo daoArticulo=new DaoArticulo();
			List<Articulo> lista = daoArticulo.listar_filtro_art(departamento, espacio);
			if (lista.isEmpty()) {
				System.out.println("No hay artículos con esos filtros");
			}
			for (Articulo a : lista) {
				System.out.println(a.getIdArticulo() + " | " + a.getNumserie() + " | " + a.getEstado());
			}
		} catch (NumberFormatException e) {
			System.out.println("El departamento y el espacio deben ser números");
		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) conJdbc.desconectar();
		}
	}
}

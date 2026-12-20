package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import dao.DaoMascota;
import jdbc.ConexionJdbc;
import pojos.Mascota;

public class grabar_mascota {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Mascota m = null;
		DaoMascota daoMascota = null;
		String nombre = null;
		String especie = null;
		String raza = null;
		String razaOpcional = null;
		Integer pesoKg = null;
		String pesoUser = null;
		String dniDuenyo = null;
		LocalDateTime fechaRegistro = null;
		String fecha = null;

		Scanner sc = new Scanner(System.in);

		System.out.print("Introduce el nombre de la mascota: ");
		nombre = sc.nextLine().trim();
		
		if (nombre.isEmpty()) {
			System.out.println("Error. El nombre es obligatorio");
			sc.close();
			return;
		}
		
		System.out.print("Introduce la especie [PERRO/GATO/AVE/REPTIL/ROEDOR] de la mascota: ");
		especie = sc.nextLine().trim().toUpperCase();
		
		if (!especie.equals("PERRO")
				&& !especie.equals("GATO")
				&& !especie.equals("AVE")
				&& !especie.equals("REPTIL")
				&& !especie.equals("ROEDOR")) {
			System.out.println("Error: La especie no es válida. Usa PERRO, GATO, AVE, REPTIL o ROEDOR.");
			sc.close();
			return;
		}
		
		System.out.print("Introduce la raza de la mascota (Enter = null): ");
		razaOpcional = sc.nextLine().trim();
		
		if (!razaOpcional.isEmpty()) {
			raza = razaOpcional;
		}
		
		System.out.print("Introduce el peso de la mascota: ");
		pesoUser = sc.nextLine().trim();

		try {
			pesoKg = Integer.valueOf(pesoUser);
			if (pesoKg <= 0 || pesoKg > 150) {
				System.out.println("Error: El peso válido debe estar entre 1 y 150 kg.");
				return;
			}
		} catch (NumberFormatException e) {
			System.out.println("Error: El peso debe ser un número entero.");
			return;
		}
		
		System.out.print("Introduce el DNI del dueño: ");
		dniDuenyo = sc.nextLine().trim();
		
		if (dniDuenyo.isEmpty()) {
			System.out.println("Error. El DNI es obligatorio");
			sc.close();
			return;
		}
		
		
		System.out.print("Introduce la fecha de alta dd/MM/yyyy HH:mm (Enter = ahora): ");
		fecha = sc.nextLine().trim();

		if (fecha.isEmpty()) {
			fechaRegistro = LocalDateTime.now();
		} else {
			try {
				DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
				fechaRegistro = LocalDateTime.parse(fecha, formato);
			} catch (DateTimeParseException e) {
				System.out.println("Error: Formato de fecha incorrecto (usa dd/MM/yyyy HH:mm).");
				sc.close();
				return;
			}
		}
		
		try {
			//Concetar con la BASE DE DATOS
			conJdbc=new ConexionJdbc("Configuracion/PropiedadesVeterinaria");
			conJdbc.conectar();
			System.out.println("Conectado");

			daoMascota = new DaoMascota();
			
			//Evitamos duplicar clave primaria antes de insertar
			Mascota mas = new Mascota(null, nombre, especie, raza, pesoKg, dniDuenyo, fechaRegistro);
			daoMascota.grabar(mas);
			System.out.println("Mascota guardada correctamente: " + mas);
			
			}catch (Exception e) {
				e.printStackTrace();
			} finally {
				if (conJdbc != null) {
					conJdbc.desconectar();
				}
				sc.close();
			}
		}
		
	

}

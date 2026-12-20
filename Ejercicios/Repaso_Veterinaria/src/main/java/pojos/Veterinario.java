package pojos;

import java.util.Objects;

public class Veterinario {

	private String numColegiado;
	private String nombre;
	private String apellidos;
	private String especialidad;
	private Boolean activo;

	public Veterinario() {
	}

	public Veterinario(String numColegiado, String nombre, String apellidos,
			String especialidad, Boolean activo) {
		this.numColegiado = numColegiado;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.especialidad = especialidad;
		this.activo = activo;
	}

	public String getNumColegiado() {
		return numColegiado;
	}

	public void setNumColegiado(String numColegiado) {
		this.numColegiado = numColegiado;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	public String getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(String especialidad) {
		this.especialidad = especialidad;
	}

	public Boolean getActivo() {
		return activo;
	}

	public void setActivo(Boolean activo) {
		this.activo = activo;
	}

	@Override
	public int hashCode() {
		return Objects.hash(numColegiado);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Veterinario other = (Veterinario) obj;
		return Objects.equals(numColegiado, other.numColegiado);
	}

	@Override
	public String toString() {
		return "Veterinario [numColegiado=" + numColegiado + ", nombre=" + nombre
				+ ", apellidos=" + apellidos + ", especialidad=" + especialidad
				+ ", activo=" + activo + "]";
	}
}
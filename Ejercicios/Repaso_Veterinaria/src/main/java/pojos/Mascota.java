package pojos;

import java.time.LocalDateTime;
import java.util.Objects;

public class Mascota {

	private Integer idMascota;
	private String nombre;
	private String especie;
	private String raza;
	private Integer pesoKg;
	private String dniDuenyo;
	private LocalDateTime fechaRegistro;

	public Mascota() {
	}

	public Mascota(Integer idMascota, String nombre, String especie, String raza,
			Integer pesoKg, String dniDuenyo, LocalDateTime fechaRegistro) {
		this.idMascota = idMascota;
		this.nombre = nombre;
		this.especie = especie;
		this.raza = raza;
		this.pesoKg = pesoKg;
		this.dniDuenyo = dniDuenyo;
		this.fechaRegistro = fechaRegistro;
	}

	public Integer getIdMascota() {
		return idMascota;
	}

	public void setIdMascota(Integer idMascota) {
		this.idMascota = idMascota;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getEspecie() {
		return especie;
	}

	public void setEspecie(String especie) {
		this.especie = especie;
	}

	public String getRaza() {
		return raza;
	}

	public void setRaza(String raza) {
		this.raza = raza;
	}

	public Integer getPesoKg() {
		return pesoKg;
	}

	public void setPesoKg(Integer pesoKg) {
		this.pesoKg = pesoKg;
	}

	public String getDniDuenyo() {
		return dniDuenyo;
	}

	public void setDniDuenyo(String dniDuenyo) {
		this.dniDuenyo = dniDuenyo;
	}

	public LocalDateTime getFechaRegistro() {
		return fechaRegistro;
	}

	public void setFechaRegistro(LocalDateTime fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idMascota);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Mascota other = (Mascota) obj;
		return Objects.equals(idMascota, other.idMascota);
	}

	@Override
	public String toString() {
		return "Mascota [idMascota=" + idMascota + ", nombre=" + nombre + ", especie=" + especie
				+ ", raza=" + raza + ", pesoKg=" + pesoKg + ", dniDuenyo=" + dniDuenyo
				+ ", fechaRegistro=" + fechaRegistro + "]";
	}
}

package pojos;

import java.time.LocalDateTime;
import java.util.Objects;

public class Cita {

	private Integer idCita;
	private Integer idMascota;
	private String numColegiado;
	private String tipoServicio;
	private String estadoCita;
	private LocalDateTime fechaCita;
	private Integer precio;
	private String observaciones;

	public Cita() {
	}

	public Cita(Integer idCita, Integer idMascota, String numColegiado, String tipoServicio,
			String estadoCita, LocalDateTime fechaCita, Integer precio, String observaciones) {
		this.idCita = idCita;
		this.idMascota = idMascota;
		this.numColegiado = numColegiado;
		this.tipoServicio = tipoServicio;
		this.estadoCita = estadoCita;
		this.fechaCita = fechaCita;
		this.precio = precio;
		this.observaciones = observaciones;
	}

	public Integer getIdCita() {
		return idCita;
	}

	public void setIdCita(Integer idCita) {
		this.idCita = idCita;
	}

	public Integer getIdMascota() {
		return idMascota;
	}

	public void setIdMascota(Integer idMascota) {
		this.idMascota = idMascota;
	}

	public String getNumColegiado() {
		return numColegiado;
	}

	public void setNumColegiado(String numColegiado) {
		this.numColegiado = numColegiado;
	}

	public String getTipoServicio() {
		return tipoServicio;
	}

	public void setTipoServicio(String tipoServicio) {
		this.tipoServicio = tipoServicio;
	}

	public String getEstadoCita() {
		return estadoCita;
	}

	public void setEstadoCita(String estadoCita) {
		this.estadoCita = estadoCita;
	}

	public LocalDateTime getFechaCita() {
		return fechaCita;
	}

	public void setFechaCita(LocalDateTime fechaCita) {
		this.fechaCita = fechaCita;
	}

	public Integer getPrecio() {
		return precio;
	}

	public void setPrecio(Integer precio) {
		this.precio = precio;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idCita);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Cita other = (Cita) obj;
		return Objects.equals(idCita, other.idCita);
	}

	@Override
	public String toString() {
		return "Cita [idCita=" + idCita + ", idMascota=" + idMascota + ", numColegiado="
				+ numColegiado + ", tipoServicio=" + tipoServicio + ", estadoCita=" + estadoCita
				+ ", fechaCita=" + fechaCita + ", precio=" + precio + ", observaciones="
				+ observaciones + "]";
	}
}
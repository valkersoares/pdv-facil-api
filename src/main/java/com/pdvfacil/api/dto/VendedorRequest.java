package com.pdvfacil.api.dto;

import com.pdvfacil.api.enumerator.PerfilUsuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class VendedorRequest {

    @NotBlank
    private String nome;

    @NotBlank
    private String matricula;

    @NotNull
    private PerfilUsuario perfil;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }
}

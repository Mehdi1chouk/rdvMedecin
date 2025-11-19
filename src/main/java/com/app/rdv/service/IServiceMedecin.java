package com.app.rdv.service;

import com.app.rdv.entities.Medecin;

import java.util.List;

public interface IServiceMedecin {
    public Medecin addMedecin(Medecin Medecin);

    public List<Medecin> getAllMedecin();
}

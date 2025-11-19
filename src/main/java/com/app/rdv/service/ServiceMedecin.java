package com.app.rdv.service;

import com.app.rdv.entities.Medecin;
import com.app.rdv.repository.MedecinRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@AllArgsConstructor
public class ServiceMedecin implements IServiceMedecin  {

    private com.app.rdv.repository.MedecinRepository medecinRepository;
    @Override
    public Medecin addMedecin(Medecin Medecin) {
        return medecinRepository .save(Medecin);
    }

    @Override
    public List<Medecin> getAllMedecin() {
        return medecinRepository.findAll();
    }
}

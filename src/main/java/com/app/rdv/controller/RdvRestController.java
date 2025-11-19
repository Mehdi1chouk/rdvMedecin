package com.app.rdv.controller;

import com.app.rdv.entities.Rdv;
import com.app.rdv.service.IServiceRdv;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@AllArgsConstructor
@RequestMapping("/api/rdv/")
public class RdvRestController {
    private IServiceRdv iServiceRdv;

    @PostMapping("add")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?>  add(@RequestBody Rdv rdv){
        Rdv rdv1 = iServiceRdv.addRdv(rdv);
                if(rdv1!=null)
                    return new ResponseEntity<>(rdv1, HttpStatus.CREATED);
                else
                    return new ResponseEntity<>("rdv non ajoutee" , HttpStatus.NOT_ACCEPTABLE);

        //return iServiceRdv.addRdv(rdv);
    }

    @GetMapping("all")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER')")
    public List<Rdv> allRdv(){
        return iServiceRdv.getAllRdv();
    }
}

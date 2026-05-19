package com.umg.microservicios.citas_service.repository;

import org.springframework.stereotype.Component;

@Component
public class MedicosClient {

    public void reservarSlot(String slotId) {
        // Stub: en producción llamaría al ms-medicos via Feign
        System.out.println("Reservando slot: " + slotId);
    }

    public void liberarSlot(String slotId) {
        // Stub: en producción llamaría al ms-medicos via Feign
        System.out.println("Liberando slot: " + slotId);
    }
}
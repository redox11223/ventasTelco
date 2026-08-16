package com.miguelAngel.backend.venta;

import com.miguelAngel.backend.venta.dto.CrearVentaRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CrearVentaRequestValidationTest {

  private static jakarta.validation.ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void setUp() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    validatorFactory.close();
  }

  @Test
  void aceptaSinPlanComoPlanActual() {
    CrearVentaRequest request = request(
            PlanVenta.SIN_PLAN,
            PlanVenta.INTERNET_300_MBPS
    );

    assertTrue(validator.validate(request).isEmpty());
  }

  @Test
  void rechazaSinPlanComoPlanNuevo() {
    CrearVentaRequest request = request(
            PlanVenta.INTERNET_100_MBPS,
            PlanVenta.SIN_PLAN
    );

    assertTrue(validator.validate(request).stream().anyMatch(
            violation -> violation.getMessage().equals("El plan nuevo no puede ser SIN_PLAN")
    ));
  }

  @Test
  void rechazaPlanesIguales() {
    CrearVentaRequest request = request(
            PlanVenta.INTERNET_300_MBPS,
            PlanVenta.INTERNET_300_MBPS
    );

    assertTrue(validator.validate(request).stream().anyMatch(
            violation -> violation.getMessage().equals(
                    "El plan nuevo debe ser diferente al plan actual"
            )
    ));
  }

  private CrearVentaRequest request(PlanVenta actual, PlanVenta nuevo) {
    return new CrearVentaRequest(
            "72845136",
            "Ana Torres",
            "987654321",
            "Av. Arequipa 123",
            actual,
            nuevo,
            new BigDecimal("89.90")
    );
  }
}

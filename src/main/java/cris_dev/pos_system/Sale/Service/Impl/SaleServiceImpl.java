package cris_dev.pos_system.Sale.Service.Impl;

import cris_dev.pos_system.CashOpening.Model.Entity.CashOpeningEntity;
import cris_dev.pos_system.CashOpening.Repository.CashOpeningRepository;
import cris_dev.pos_system.InventoryMovement.Model.Entity.InventoryMovementEntity;
import cris_dev.pos_system.InventoryMovement.Repository.InventoryMovementRepository;
import cris_dev.pos_system.PaymentMethod.Model.Entity.PaymentMethodEntity;
import cris_dev.pos_system.PaymentMethod.Repository.PaymentMethodRepository;
import cris_dev.pos_system.Product.Model.Entity.ProductEntity;
import cris_dev.pos_system.Product.Repository.ProductRepository;
import cris_dev.pos_system.Sale.Model.DTO.Request.SaleCreateRequest;
import cris_dev.pos_system.Sale.Model.DTO.Response.SaleResponse;
import cris_dev.pos_system.Sale.Model.Entity.SaleEntity;
import cris_dev.pos_system.Sale.Repository.SaleRepository;
import cris_dev.pos_system.Sale.Service.SaleService;
import cris_dev.pos_system.Sale.Utils.SaleTransform;
import cris_dev.pos_system.SaleDetail.Model.Entity.SaleDetailEntity;
import cris_dev.pos_system.SaleDetail.Repository.SaleDetailRepository;
import cris_dev.pos_system.TaxRate.Model.Entity.TaxRateEntity;
import cris_dev.pos_system.TaxRate.Repository.TaxRateRepository;
import cris_dev.pos_system.User.Model.Entity.UserEntity;
import cris_dev.pos_system.User.Repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements SaleService {

    @PersistenceContext
    private EntityManager entityManager;

    private final SaleRepository saleServiceRepository;
    private final UserRepository userRepository;
    private final CashOpeningRepository cashOpeningRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final SaleDetailRepository saleDetailRepository;
    private final ProductRepository productRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final TaxRateRepository taxRateRepository;

    @Override
    public Page<SaleResponse> getAllSales(
            String cash_register,
            String payment_method,
            Pageable pageable) {

        String cr = null;
        String pm = null;

        if (cash_register != null && cash_register.matches("(CAJA|caja)" + "-\\d\\d")) {
            cr = cash_register.trim().toUpperCase();
        }
        if (payment_method != null) {
            pm = payment_method.trim().toUpperCase();
        }

        return saleServiceRepository.historySales(
                cr,
                pm,
                pageable).map(SaleTransform::sales);
    }

    @Transactional
    @Override
    public String createSale(SaleCreateRequest payload) {

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;
        Integer ptax = 0;

        // comprobar usuario rol de caja
        UserEntity user = userRepository.findById(payload.user_id()).filter(us -> us.getRoles().stream().anyMatch(rol -> rol.getDescription().equals("CAJA"))).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado o rol invalido."));

        // comprobar q la caja va con este usuario
        CashOpeningEntity cashOp = cashOpeningRepository.findById(payload.cash_op()).filter(co -> co.getUser().getId().equals(user.getId())).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "La caja no tiene relacion con el usuario."));

        // comprobar metodo de pago existe
        PaymentMethodEntity payment = paymentMethodRepository.findById(payload.payment_id()).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Metodo de pago no encontrado."));

        // obteniendo IGV
        TaxRateEntity current = taxRateRepository.findByStatusAndEffectiveToIsNull("A").orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No hay tax en vigencia actualmente"));

        ptax = current.getRate();

        SaleEntity sale = new SaleEntity();
        sale.setUser(user);
        sale.setCashOpening(cashOp);
        sale.setPaymentMethod(payment);

        saleServiceRepository.saveAndFlush(sale);

        entityManager.refresh(sale);

        List<SaleDetailEntity> details = new ArrayList<>();
        List<InventoryMovementEntity> inventory = new ArrayList<>();

        for (SaleCreateRequest.ProductRequest product : payload.products()) {
            ProductEntity pr = productRepository.findById(product.id()).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado."));

            total = total.add(pr.getSalePrice().multiply(BigDecimal.valueOf(product.quantity())));

            SaleDetailEntity sd = new SaleDetailEntity();

            sd.setSale(sale);
            sd.setProduct(pr);
            sd.setQuantity(product.quantity());
            sd.setUnitPrice(pr.getSalePrice());
            sd.setAmount(total);

            details.add(sd);

            InventoryMovementEntity im = new InventoryMovementEntity();

            im.setProduct(pr);
            im.setSale(sale);
            im.setUser(user);
            im.setType("VENTA");
            im.setQuantity(product.quantity());
            im.setPreviousStock(pr.getStock());
            im.setNewStock(pr.getStock() - product.quantity());

            inventory.add(im);
        }

        saleDetailRepository.saveAll(details);
        inventoryMovementRepository.saveAll(inventory);

        subtotal = total.multiply(BigDecimal.valueOf(100).subtract(BigDecimal.valueOf(ptax))).divide(BigDecimal.valueOf(100));

        BigDecimal tax = total.multiply(BigDecimal.valueOf(ptax).divide(BigDecimal.valueOf(100)));

        sale.setSubtotal(subtotal);
        sale.setPtax(ptax);
        sale.setTax(tax);
        sale.setTotal(total);

        return "Venta realizada con exito.";
    }

    //revert
    // buscar por codigo de venta
    // hacer una copia e inactivarla
    // con la copia descartar productos y hacer devoluciones

}

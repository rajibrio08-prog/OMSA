package com.example.webapp.controller;

import com.example.webapp.model.Item;
import com.example.webapp.service.ItemService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

// Super CSV imports
import org.supercsv.cellprocessor.CellProcessorAdaptor;
import org.supercsv.cellprocessor.ift.CellProcessor;
import org.supercsv.exception.SuperCsvCellProcessorException;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.io.ICsvBeanWriter;
import org.supercsv.prefs.CsvPreference;
import org.supercsv.util.CsvContext;

@Controller
public class ItemDetailsController {

    @Autowired
    private ItemService itemService;

    private boolean isNotLoggedIn(HttpSession session) {
        return session.getAttribute("loggedIn") == null || !(Boolean) session.getAttribute("loggedIn");
    }

    /* ===============================
          CUSTOM LocalDate CSV Processor
       =============================== */
    private static class LocalDateToCsvString extends CellProcessorAdaptor {
        private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        @Override
        public Object execute(Object value, CsvContext context) {
            if (value == null) return next.execute(null, context);
            if (!(value instanceof LocalDate)) {
                throw new SuperCsvCellProcessorException(LocalDate.class, value, context, this);
            }
            return next.execute(((LocalDate) value).format(formatter), context);
        }
    }

    /* ===============================
               SHOW FORM (NEW ITEM)
       =============================== */
    @GetMapping("/items")
    public String showItemPage(Model model, HttpSession session) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        if (!model.containsAttribute("foundItem")) {
            model.addAttribute("foundItem", new Item());
        }

        model.addAttribute("items", itemService.getAllItems());
        return "item-details";
    }

    /* ===============================
              SEARCH by Invoice
       =============================== */
    @GetMapping("/items/search")
    public String searchItem(@RequestParam(required = false) String purchaseInvoice,
                             @RequestParam(required = false) String sellingInvoice,
                             RedirectAttributes redirect,
                             HttpSession session) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        Optional<Item> found = Optional.empty();
        String invoice = null;

        if (purchaseInvoice != null && !purchaseInvoice.isBlank()) {
            found = itemService.findByPurchaseInvoiceNumber(purchaseInvoice.trim());
            invoice = purchaseInvoice.trim();
        }
        else if (sellingInvoice != null && !sellingInvoice.isBlank()) {
            found = itemService.findBySellingInvoiceNumber(sellingInvoice.trim());
            invoice = sellingInvoice.trim();
        }

        if (found.isPresent()) {
            redirect.addFlashAttribute("foundItem", found.get());
            redirect.addFlashAttribute("success", "Item found for invoice: " + invoice);
        } else {
            redirect.addFlashAttribute("error", "Item not found for invoice: " + invoice);
        }

        return "redirect:/items";
    }

    /* ===============================
             EDIT ITEM by ID
       =============================== */
    @GetMapping("/items/edit")
    public String editItem(@RequestParam Long id,
                           RedirectAttributes redirect,
                           HttpSession session) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        Optional<Item> item = itemService.findById(id);

        if (item.isEmpty()) {
            redirect.addFlashAttribute("error", "Item not found (ID: " + id + ")");
            return "redirect:/items";
        }

        redirect.addFlashAttribute("foundItem", item.get());
        return "redirect:/items";
    }

    /* ===============================
          SAVE or UPDATE ITEM
       =============================== */
    @PostMapping("/items/save")
    public String saveItem(@ModelAttribute("foundItem") Item form,
                           RedirectAttributes redirect,
                           HttpSession session) {

        if (isNotLoggedIn(session)) return "redirect:/login";

        try {
            Item item;

            // IF ID exists → UPDATE
            if (form.getId() != null) {
                Optional<Item> dbItem = itemService.findById(form.getId());
                if (dbItem.isEmpty()) {
                    redirect.addFlashAttribute("error", "Item not found for update!");
                    return "redirect:/items";
                }

                // Existing object
                item = dbItem.get();

                // Only update fields that are provided (do not erase old values)
                if (form.getOrderId() != null) item.setOrderId(form.getOrderId());
                if (form.getOrderName() != null) item.setOrderName(form.getOrderName());
                if (form.getPurchaseInvoiceNumber() != null) item.setPurchaseInvoiceNumber(form.getPurchaseInvoiceNumber());
                if (form.getInvoiceDate() != null) item.setInvoiceDate(form.getInvoiceDate());
                if (form.getReceiveDate() != null) item.setReceiveDate(form.getReceiveDate());
                if (form.getHsnCode() != null) item.setHsnCode(form.getHsnCode());
                if (form.getUnits() != null) item.setUnits(form.getUnits());

                if (form.getPurchaseAmount() != null) item.setPurchaseAmount(form.getPurchaseAmount());
                if (form.getPurchaseIgstAmount() != null) item.setPurchaseIgstAmount(form.getPurchaseIgstAmount());

                if (form.getSellingInvoiceNumber() != null) item.setSellingInvoiceNumber(form.getSellingInvoiceNumber());
                if (form.getShipmentDate() != null) item.setShipmentDate(form.getShipmentDate());
                if (form.getShipmentInvoiceNumber() != null) item.setShipmentInvoiceNumber(form.getShipmentInvoiceNumber());
                if (form.getSellingDate() != null) item.setSellingDate(form.getSellingDate());

                if (form.getSellingAmount() != null) item.setSellingAmount(form.getSellingAmount());
                if (form.getSellingIgstAmount() != null) item.setSellingIgstAmount(form.getSellingIgstAmount());
            }
            else {
                // NEW ITEM
                item = form;
            }

            // Recalculate totals
            BigDecimal pAmt = item.getPurchaseAmount() == null ? BigDecimal.ZERO : item.getPurchaseAmount();
            BigDecimal pIgst = item.getPurchaseIgstAmount() == null ? BigDecimal.ZERO : item.getPurchaseIgstAmount();
            item.setTotalPurchaseAmount(pAmt.add(pIgst));

            BigDecimal sAmt = item.getSellingAmount() == null ? BigDecimal.ZERO : item.getSellingAmount();
            BigDecimal sIgst = item.getSellingIgstAmount() == null ? BigDecimal.ZERO : item.getSellingIgstAmount();
            item.setTotalSellingAmount(sAmt.add(sIgst));

            itemService.saveItem(item);

            redirect.addFlashAttribute("success", "Item Saved Successfully! (ID: " + item.getId() + ")");

        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error saving item: " + e.getMessage());
        }

        return "redirect:/items";
    }

    /* ===============================
          CSV DOWNLOAD
       =============================== */
    @GetMapping("/items/download")
    public void download(HttpServletResponse response, HttpSession session) throws IOException {

        if (isNotLoggedIn(session)) {
            response.sendRedirect("/login");
            return;
        }

        List<Item> items = itemService.getAllItems();

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"items_" + LocalDate.now() + ".csv\"");

        try (Writer writer = response.getWriter();
             ICsvBeanWriter csv = new CsvBeanWriter(writer, CsvPreference.STANDARD_PREFERENCE)) {

            String[] header = {
                    "id", "orderId", "orderName", "purchaseInvoiceNumber",
                    "invoiceDate", "receiveDate", "purchaseAmount", "purchaseIgstAmount",
                    "totalPurchaseAmount", "hsnCode", "units",
                    "sellingInvoiceNumber", "shipmentDate", "shipmentInvoiceNumber",
                    "sellingDate", "sellingAmount", "sellingIgstAmount", "totalSellingAmount"
            };

            CellProcessor[] processors = new CellProcessor[]{
                    null, null, null, null,
                    new LocalDateToCsvString(), new LocalDateToCsvString(),
                    null, null, null, null, null,
                    null, new LocalDateToCsvString(), null,
                    new LocalDateToCsvString(), null, null, null
            };

            csv.writeHeader(header);

            for (Item item : items) {
                csv.write(item, header, processors);
            }
        }
    }
}

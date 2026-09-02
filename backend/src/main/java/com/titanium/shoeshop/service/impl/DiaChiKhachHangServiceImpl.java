package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.dto.DiaChiKhachHangDTO;
import com.titanium.shoeshop.entity.DiaChiKhachHang;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.DiaChiKhachHangRepository;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.service.DiaChiKhachHangService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiaChiKhachHangServiceImpl implements DiaChiKhachHangService {

    private final DiaChiKhachHangRepository diaChiKhachHangRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DiaChiKhachHangDTO> getAddressesByCustomerId(Long customerId) {
        verifyCustomerExists(customerId);
        List<DiaChiKhachHang> list = diaChiKhachHangRepository.findAllByUserIdOrdered(customerId);
        return list.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DiaChiKhachHangDTO getAddressById(Long customerId, Long addressId) {
        DiaChiKhachHang entity = diaChiKhachHangRepository.findByIdAndNguoiDungId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ ID " + addressId + " của khách hàng " + customerId));
        return mapToDTO(entity);
    }

    @Override
    @Transactional
    public DiaChiKhachHangDTO createAddress(Long customerId, DiaChiKhachHangDTO request) {
        NguoiDung customer = verifyCustomerExists(customerId);
        
        List<DiaChiKhachHang> existing = diaChiKhachHangRepository.findByNguoiDungIdOrderByIdDesc(customerId);
        boolean makeDefault = existing.isEmpty() || Boolean.TRUE.equals(request.getLaMacDinh());

        if (makeDefault) {
            existing.forEach(a -> {
                if (Boolean.TRUE.equals(a.getLaMacDinh())) {
                    a.setLaMacDinh(false);
                    diaChiKhachHangRepository.save(a);
                }
            });
        }

        String fullAddress = request.getDiaChiDayDu();
        if (fullAddress == null || fullAddress.trim().isEmpty()) {
            fullAddress = buildFullAddress(request.getDiaChiChiTiet(), request.getPhuongXa(), request.getQuanHuyen(), request.getTinhThanhPho());
        }

        String receiverName = request.getTenNguoiNhan();
        if (receiverName == null || receiverName.trim().isEmpty()) {
            receiverName = customer.getHoTen();
        }

        String receiverPhone = request.getSoDienThoaiNhan();
        if (receiverPhone == null || receiverPhone.trim().isEmpty()) {
            receiverPhone = customer.getSoDienThoai();
        }

        String label = request.getTenGoiNho();
        if (label == null || label.trim().isEmpty()) {
            label = "Nhà riêng";
        }

        DiaChiKhachHang entity = DiaChiKhachHang.builder()
                .nguoiDung(customer)
                .tenNguoiNhan(receiverName != null ? receiverName : "Khách hàng")
                .soDienThoaiNhan(receiverPhone != null ? receiverPhone : "0900000000")
                .tinhThanhPho(request.getTinhThanhPho())
                .quanHuyen(request.getQuanHuyen())
                .phuongXa(request.getPhuongXa())
                .diaChiChiTiet(request.getDiaChiChiTiet())
                .diaChiDayDu(fullAddress)
                .tenGoiNho(label)
                .laMacDinh(makeDefault)
                .build();

        DiaChiKhachHang saved = diaChiKhachHangRepository.save(entity);
        return mapToDTO(saved);
    }

    @Override
    @Transactional
    public DiaChiKhachHangDTO updateAddress(Long customerId, Long addressId, DiaChiKhachHangDTO request) {
        verifyCustomerExists(customerId);
        DiaChiKhachHang entity = diaChiKhachHangRepository.findByIdAndNguoiDungId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ ID " + addressId + " của khách hàng " + customerId));

        if (Boolean.TRUE.equals(request.getLaMacDinh())) {
            List<DiaChiKhachHang> all = diaChiKhachHangRepository.findByNguoiDungIdOrderByIdDesc(customerId);
            all.forEach(a -> {
                if (!a.getId().equals(addressId) && Boolean.TRUE.equals(a.getLaMacDinh())) {
                    a.setLaMacDinh(false);
                    diaChiKhachHangRepository.save(a);
                }
            });
            entity.setLaMacDinh(true);
        } else if (request.getLaMacDinh() != null) {
            entity.setLaMacDinh(request.getLaMacDinh());
        }

        if (request.getTenNguoiNhan() != null && !request.getTenNguoiNhan().trim().isEmpty()) {
            entity.setTenNguoiNhan(request.getTenNguoiNhan().trim());
        }
        if (request.getSoDienThoaiNhan() != null && !request.getSoDienThoaiNhan().trim().isEmpty()) {
            entity.setSoDienThoaiNhan(request.getSoDienThoaiNhan().trim());
        }
        if (request.getTinhThanhPho() != null) {
            entity.setTinhThanhPho(request.getTinhThanhPho());
        }
        if (request.getQuanHuyen() != null) {
            entity.setQuanHuyen(request.getQuanHuyen());
        }
        if (request.getPhuongXa() != null) {
            entity.setPhuongXa(request.getPhuongXa());
        }
        if (request.getDiaChiChiTiet() != null) {
            entity.setDiaChiChiTiet(request.getDiaChiChiTiet());
        }
        if (request.getTenGoiNho() != null && !request.getTenGoiNho().trim().isEmpty()) {
            entity.setTenGoiNho(request.getTenGoiNho().trim());
        }

        String fullAddress = request.getDiaChiDayDu();
        if (fullAddress != null && !fullAddress.trim().isEmpty()) {
            entity.setDiaChiDayDu(fullAddress.trim());
        } else {
            entity.setDiaChiDayDu(buildFullAddress(entity.getDiaChiChiTiet(), entity.getPhuongXa(), entity.getQuanHuyen(), entity.getTinhThanhPho()));
        }

        DiaChiKhachHang updated = diaChiKhachHangRepository.save(entity);
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long customerId, Long addressId) {
        verifyCustomerExists(customerId);
        List<DiaChiKhachHang> all = diaChiKhachHangRepository.findByNguoiDungIdOrderByIdDesc(customerId);
        boolean found = false;
        for (DiaChiKhachHang a : all) {
            if (a.getId().equals(addressId)) {
                a.setLaMacDinh(true);
                found = true;
            } else {
                a.setLaMacDinh(false);
            }
        }
        if (!found) {
            throw new ResourceNotFoundException("Không tìm thấy địa chỉ ID " + addressId + " của khách hàng " + customerId);
        }
        diaChiKhachHangRepository.saveAll(all);
    }

    @Override
    @Transactional
    public void deleteAddress(Long customerId, Long addressId) {
        verifyCustomerExists(customerId);
        DiaChiKhachHang entity = diaChiKhachHangRepository.findByIdAndNguoiDungId(addressId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ ID " + addressId + " của khách hàng " + customerId));

        boolean wasDefault = Boolean.TRUE.equals(entity.getLaMacDinh());
        diaChiKhachHangRepository.delete(entity);

        if (wasDefault) {
            List<DiaChiKhachHang> remaining = diaChiKhachHangRepository.findByNguoiDungIdOrderByIdDesc(customerId);
            if (!remaining.isEmpty()) {
                DiaChiKhachHang newDefault = remaining.get(0);
                newDefault.setLaMacDinh(true);
                diaChiKhachHangRepository.save(newDefault);
            }
        }
    }

    private NguoiDung verifyCustomerExists(Long customerId) {
        NguoiDung customer = nguoiDungRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng có ID: " + customerId));
        if (Boolean.FALSE.equals(customer.getTrangThaiHoatDong())) {
            throw new BadRequestException("Tài khoản của bạn hiện đang bị KHÓA / NGỪNG HOẠT ĐỘNG. Không thể truy cập hoặc cập nhật sổ địa chỉ!");
        }
        return customer;
    }

    private String buildFullAddress(String street, String ward, String district, String province) {
        StringBuilder sb = new StringBuilder();
        if (street != null && !street.trim().isEmpty()) {
            sb.append(street.trim());
        }
        if (ward != null && !ward.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(ward.trim());
        }
        if (district != null && !district.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(district.trim());
        }
        if (province != null && !province.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(province.trim());
        }
        return sb.length() > 0 ? sb.toString() : "Chưa cập nhật địa chỉ";
    }

    private DiaChiKhachHangDTO mapToDTO(DiaChiKhachHang d) {
        return DiaChiKhachHangDTO.builder()
                .id(d.getId())
                .idNguoiDung(d.getNguoiDung() != null ? d.getNguoiDung().getId() : null)
                .tenNguoiNhan(d.getTenNguoiNhan())
                .soDienThoaiNhan(d.getSoDienThoaiNhan())
                .tinhThanhPho(d.getTinhThanhPho())
                .quanHuyen(d.getQuanHuyen())
                .phuongXa(d.getPhuongXa())
                .diaChiChiTiet(d.getDiaChiChiTiet())
                .diaChiDayDu(d.getDiaChiDayDu())
                .tenGoiNho(d.getTenGoiNho() != null ? d.getTenGoiNho() : "Nhà riêng")
                .laMacDinh(d.getLaMacDinh() != null ? d.getLaMacDinh() : false)
                .ngayTao(d.getNgayTao())
                .ngayCapNhat(d.getNgayCapNhat())
                .build();
    }
}

package ru.kafpin.javafxclient.models;

import java.time.LocalDate;

public class ServicemanDTO {
    private String surname;
    private String name;
    private String patronymic;
    private String nationality;
    private LocalDate birthDate;
    private String position;
    private String rankTitle;
    private Long addressId;

    public ServicemanDTO() {
    }

    public static ServicemanDTO fromServiceman(Serviceman s) {
        ServicemanDTO dto = new ServicemanDTO();
        dto.setSurname(s.getSurname());
        dto.setName(s.getName());
        dto.setPatronymic(s.getPatronymic());
        dto.setNationality(s.getNationality());
        dto.setBirthDate(s.getBirthDate());
        dto.setPosition(s.getPosition());
        dto.setRankTitle(s.getRank() != null ? s.getRank().getTitle() : null);
        dto.setAddressId(s.getAddress() != null ? s.getAddress().getId() : null);
        return dto;
    }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPatronymic() { return patronymic; }
    public void setPatronymic(String patronymic) { this.patronymic = patronymic; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getRankTitle() { return rankTitle; }
    public void setRankTitle(String rankTitle) { this.rankTitle = rankTitle; }

    public Long getAddressId() { return addressId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }
}

//{
//        "surname": "Сидоров",
//        "rankTitle": "Рядовой",
//        "addressId": 1
//        }
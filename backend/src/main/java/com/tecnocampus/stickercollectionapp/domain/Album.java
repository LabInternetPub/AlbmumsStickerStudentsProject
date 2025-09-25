package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalDate beginningDate;
    private LocalDate endingDate;

    private boolean isPublic = true;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private User editor;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "album_id")
    private List<Section> sectionList = new ArrayList<Section>();

    public Album(String name, LocalDate endingDate, User editor) throws InvalidParamsException {
        if(endingDate.isBefore(LocalDate.now()))
            throw new InvalidParamsException("Ending date must be in the future");
        this.name = name;
        this.beginningDate = LocalDate.now();
        this.endingDate = endingDate;
        this.editor = editor;
    }

    public List<Section> getSectionList() {
        return sectionList;
    }
    
    public Album() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getBeginningDate() {
        return beginningDate;
    }

    public LocalDate getEndingDate() {
        return endingDate;
    }

    public User getEditor() {
        return editor;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Section getSection(int sectionNumber) throws InvalidParamsException {
        try {
            return sectionList.get(sectionNumber-1);
        } catch (IndexOutOfBoundsException e) {
            throw new InvalidParamsException("Section number out of bounds");
        }
    }

    public boolean isEditor(User user) {
        return editor.equals(user);
    }


    public boolean isOpen() {
        return LocalDate.now().isAfter(beginningDate) && LocalDate.now().isBefore(endingDate);
    }

    public Section findSection(Integer sectionNumber) {
        return sectionList.get(sectionNumber-1);
    }

    public Sticker findSticker(Integer stickerNumber) throws Exception{
        int count = 0;
        for(Section section : sectionList) {
            if(count + section.getStickerList().size() >= stickerNumber) {
                return section.getSticker(stickerNumber - count);
            }
        }
        throw new NotFoundException("Sticker not found");
    }

    public void addSection(Section section) {
        sectionList.add(section);
    }

    public void toggleVisibility() {
        isPublic = !isPublic;
    }
}

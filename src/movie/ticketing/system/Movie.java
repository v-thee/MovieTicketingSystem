package movie.ticketing.system;

import javax.swing.ImageIcon;

public class Movie {
    // Fields/Attributes
    private String title;
    private String description;
    private String ageRating;
    private String genres;
    private String duration;
    private String schedules;
    private String cinemaRoom;
    private ImageIcon poster;
    private String posterPath; // To store the path of the poster image file

    // Constructor - Initialize all fields when creating a Movie object
    public Movie(String title, String description, String ageRating, String genres, 
                String duration, String schedules, String cinemaRoom, ImageIcon poster, String posterPath) {
        this.title = title;
        this.description = description;
        this.ageRating = ageRating;
        this.genres = genres;
        this.duration = duration;
        this.schedules = schedules;
        this.cinemaRoom = cinemaRoom;
        this.poster = poster;
        this.posterPath = posterPath;
    }

    // Getters - Allow other classes to access the private fields
    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getAgeRating() {
        return ageRating;
    }

    public String getGenres() {
        return genres;
    }

    public String getDuration() {
        return duration;
    }

    public String getSchedules() {
        return schedules;
    }

    public String getCinemaRoom() {
        return cinemaRoom;
    }

    public ImageIcon getPoster() {
        return poster;
    }

    public String getPosterPath() {
        return posterPath;
    }

    // Setters - Allow other classes to modify the private fields
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAgeRating(String ageRating) {
        this.ageRating = ageRating;
    }

    public void setGenres(String genres) {
        this.genres = genres;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public void setSchedules(String schedules) {
        this.schedules = schedules;
    }

    public void setCinemaRoom(String cinemaRoom) {
        this.cinemaRoom = cinemaRoom;
    }

    public void setPoster(ImageIcon poster) {
        this.poster = poster;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    // Optional: Override toString() for easy debugging
    @Override
    public String toString() {
        return "Movie [title=" + title + ", description=" + description + ", ageRating=" + ageRating 
                + ", genres=" + genres + ", duration=" + duration + ", schedules=" + schedules 
                + ", cinemaRoom=" + cinemaRoom + ", posterPath=" + posterPath + "]";
    }
}
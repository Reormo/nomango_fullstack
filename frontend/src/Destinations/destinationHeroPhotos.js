// Licensed city panoramas. These are NOT derived from individual Place photos.
// The 1280px thumbnail URLs are the preview targets shown on the Commons file pages.
// If an asset is unavailable the caller must render a neutral background, never a random Place photo.
const HERO_PHOTOS = Object.freeze({
  tokyo: {
    src: "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cf/Shinjuku_skyline%2C_Tokyo_-_Sony_A7R_%2811831328835%29.jpg/1280px-Shinjuku_skyline%2C_Tokyo_-_Sony_A7R_%2811831328835%29.jpg",
    author: "Luke Ma", license: "CC BY 2.0",
    source: "https://commons.wikimedia.org/wiki/File:Shinjuku_skyline,_Tokyo_-_Sony_A7R_(11831328835).jpg",
  },
  "hong-kong": {
    src: "https://upload.wikimedia.org/wikipedia/commons/thumb/7/79/Skyline_and_Victoria_Harbour_at_dusk%2C_view_from_Victoria_Peak%2C_Hong_Kong%2C_China_-_%E9%A6%99%E6%B8%AF%EF%BC%8C%E4%B8%AD%E5%9B%BD_%2816215094838%29.jpg/1280px-Skyline_and_Victoria_Harbour_at_dusk%2C_view_from_Victoria_Peak%2C_Hong_Kong%2C_China_-_%E9%A6%99%E6%B8%AF%EF%BC%8C%E4%B8%AD%E5%9B%BD_%2816215094838%29.jpg",
    author: "Romain Pontida", license: "CC BY-SA 2.0",
    source: "https://commons.wikimedia.org/wiki/File:Skyline_and_Victoria_Harbour_at_dusk,_view_from_Victoria_Peak,_Hong_Kong,_China_-_%E9%A6%99%E6%B8%AF%EF%BC%8C%E4%B8%AD%E5%9B%BD_(16215094838).jpg",
  },
  osaka: {
    src: "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f3/D%C5%8Dtonbori_at_night%2C_Osaka_%2819551420339%29.jpg/1280px-D%C5%8Dtonbori_at_night%2C_Osaka_%2819551420339%29.jpg",
    author: "Kristoffer Trolle", license: "CC BY 2.0",
    source: "https://commons.wikimedia.org/wiki/File:D%C5%8Dtonbori_at_night,_Osaka_(19551420339).jpg",
  },
});

export function getDestinationHero(code) {
  return Object.prototype.hasOwnProperty.call(HERO_PHOTOS, code) ? HERO_PHOTOS[code] : null;
}

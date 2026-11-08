import { createPlaceImageResolver, placeImageUrl, resolvePlaceImage, withPlaceImage } from "./placeImageResolver";
import images from "../data/placeImages.json";

const korea = { placeId: 77, placeName: "동명 공원", countryCode: "KR", region: "서울", address: "서울 공원 주소", latitude: 37.57, longitude: 126.98, imageUrl: "/verified-korea.jpg" };
const america = { ...korea, placeId: 88, countryCode: "US", region: "뉴욕", address: "New York Park", latitude: 40.77, longitude: -73.97, imageUrl: "/verified-us.jpg" };
const resolve = createPlaceImageResolver([korea, america]);
const place = record => ({ id: record.placeId, name: record.placeName, region: record.region, address: record.address, latitude: record.latitude, longitude: record.longitude });

test("same names in different countries use geographic identity; a conflicting stable ID fails closed", () => {
  expect(resolve(place(korea))).toBe(korea);
  expect(resolve(place(america))).toBe(america);
  expect(resolve({ ...place(america), id: korea.placeId })).toBe(america);
  expect(resolve({ ...place(america), placeId: korea.placeId })).toBeNull();
  expect(resolve({ ...place(korea), countryCode: "US" })).toBeNull();
  expect(resolve({ ...place(korea), region: "부산" })).toBeNull();
  expect(resolve({ ...place(korea), address: "다른 주소" })).toBeNull();
});

test("an unknown place, a name alone, invalid coordinates and ambiguous candidates never choose a photo", () => {
  expect(resolve({ name: korea.placeName })).toBeNull();
  expect(resolve({ ...place(korea), id: 999, name: "다른 장소" })).toBeNull();
  expect(resolve({ ...place(korea), latitude: NaN })).toBeNull();
  expect(resolve({ ...place(korea), latitude: 0, longitude: 0 })).toBeNull();
  const ambiguous = createPlaceImageResolver([{ ...korea, placeId: null }, { ...korea, placeId: null, imageUrl: "/other.jpg" }]);
  expect(ambiguous(place(korea))).toBeNull();
});

test("trip visit IDs do not replace place IDs, and original API metadata survives UI normalization", () => {
  expect(resolve({ id: 9123, placeId: 77, placeName: korea.placeName, address: korea.address, latitude: korea.latitude, longitude: korea.longitude })).toBe(korea);
  expect(resolve({ title: "화면 제목", originalData: place(korea) })).toBe(korea);
});

test("the trip display group OVERSEAS retains precise place matching and cannot match Korea", () => {
  expect(resolve({ ...place(america), countryCode: "OVERSEAS" })).toBe(america);
  expect(resolve({ ...place(korea), countryCode: "OVERSEAS" })).toBeNull();
  expect(resolve({ ...place(america), countryCode: "unverified-country" })).toBeNull();
});

test("verified production Rinku ID and multilingual names resolve to one photo and reject contradictory fields", () => {
  const photo = images.find(p => p.placeName === "린쿠 프리미엄 아울렛");
  expect(photo.placeId).toBe(16);
  const raw = { id: 16, name: photo.placeName, region: "오사카", countryCode: "JP", address: photo.address, latitude: photo.latitude, longitude: photo.longitude };
  for (const name of [photo.placeName, "Rinku Premium Outlets", "りんくうプレミアム・アウトレット", "린쿠 프리미엄 아웃렛"]) {
    expect(resolvePlaceImage({ ...raw, name })).toBe(photo);
  }
  expect(resolvePlaceImage({ ...raw, name: "Rinku Premium Outlets", region: "Osaka" })).toBe(photo);
  expect(resolvePlaceImage({ ...raw, region: "大阪", countryCode: "日本" })).toBe(photo);
  expect(resolvePlaceImage({ ...raw, countryCode: "US" })).toBeNull();
  expect(resolvePlaceImage({ ...raw, region: "도쿄" })).toBeNull();
  expect(resolvePlaceImage({ ...raw, latitude: 35.68, longitude: 139.76 })).toBeNull();
});

test("the actual mixed-script park names use explicit verified aliases without changing API names", () => {
  for (const name of ["우에노 은賜 공원", "이노카시라 은賜 공원"]) {
    const photo = images.find(p => p.aliases?.includes(name));
    expect(photo).toBeDefined();
    const raw = { id: photo.placeId, name, region: "도쿄", address: photo.address, latitude: photo.latitude, longitude: photo.longitude };
    expect(resolvePlaceImage(raw)).toBe(photo);
    expect(withPlaceImage(raw).name).toBe(name);
  }
});

test("known backend IDs and photo paths are unique, and every entry retains complete credit information", () => {
  const ids = images.filter(p => p.placeId != null).map(p => p.placeId);
  expect(ids.every(id => Number.isSafeInteger(id) && id > 0)).toBe(true);
  expect(new Set(ids).size).toBe(ids.length);
  expect(new Set(images.map(p => p.imageUrl)).size).toBe(images.length);
  for (const photo of images) {
    expect(photo.imageTitle).toBeTruthy();
    expect(photo.author).toBeTruthy();
    expect(photo.licenseUrl).toMatch(/^https?:\/\//);
  }
});

test("all published photos have provenance and resolve equally from catalog and trip payloads without changing IDs", () => {
  for (const image of images) {
    const original = { id: 90000, name: image.placeName, region: image.region, address: image.address, latitude: image.latitude, longitude: image.longitude };
    const tripPlace = { id: 50000, placeId: original.id, placeName: original.name, address: original.address, latitude: original.latitude, longitude: original.longitude, countryCode: image.countryCode === "KR" ? "KR" : "OVERSEAS" };
    expect(resolvePlaceImage(original)).toBe(image);
    expect(resolvePlaceImage(tripPlace)).toBe(image);
    expect(image).toMatchObject({ imageSource: expect.stringMatching(/^https:\/\/commons.wikimedia.org\//), author: expect.any(String), license: expect.any(String), licenseUrl: expect.stringMatching(/^https?:\/\//) });
    expect(image.author.length).toBeGreaterThan(0);
    const enriched = withPlaceImage(original);
    expect(enriched.id).toBe(original.id);
    expect(original).not.toHaveProperty("imageUrl");
    expect(enriched.latitude).toBe(original.latitude);
  }
});

test("approved first-batch photo additions preserve identity, credit and fixed-size remote Wikimedia URLs", () => {
  const expected = ["코엑스 별마당도서관", "혼톰 케이블카", "월트 디즈니 콘서트홀", "코니아일랜드 루나파크"];
  for (const name of expected) {
    const photo = images.find(image => image.placeName === name);
    expect(photo).toBeDefined();
    expect(photo.placeId).toBeNull(); // Historical production IDs must not be guessed.
    expect(photo.imageUrl).toMatch(/^https:\/\/upload\.wikimedia\.org\/wikipedia\/commons\/thumb\//);
    expect(photo.imageUrl).toContain("/640px-");
    expect(photo.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(photo.licenseUrl).toMatch(/^https:\/\//);
    const original = { id: 90000, name, region: photo.region, address: photo.address,
      latitude: photo.latitude, longitude: photo.longitude };
    expect(resolvePlaceImage(original)).toBe(photo);
    expect(withPlaceImage(original).imageUrl).toBe(photo.imageUrl);
    expect(resolvePlaceImage({ ...original, name: "전혀 다른 장소" })).toBeNull();
  }
});

test("unverified photo URLs are not permitted as an external image source", () => {
  const { placeImageUrl } = require("./placeImageResolver");
  expect(placeImageUrl({ imageUrl: "https://example.com/elsewhere.jpg" })).toBe("");
  expect(placeImageUrl({ imageUrl: "http://upload.wikimedia.org/elsewhere.jpg" })).toBe("");
  expect(placeImageUrl({ imageUrl: "//example.com/elsewhere.jpg" })).toBe("");
  expect(placeImageUrl({ imageUrl: "/place-images/verified.jpg" })).toBe("/place-images/verified.jpg");
});
test("verified Commons image has a constrained single fallback without arbitrary host redirects", () => {
  const { alternatePlaceImageUrl } = require("./placeImageResolver");
  const photo = images.find(image => image.placeName === "코엑스 별마당도서관");
  const fallback = alternatePlaceImageUrl(photo);
  expect(fallback).toBe(
    "https://commons.wikimedia.org/wiki/Special:Redirect/file/Books_in_Byeolmadang_Library_(254828841).jpg?width=640"
  );
  expect(alternatePlaceImageUrl(images[0])).toBe("");
  expect(alternatePlaceImageUrl({ imageUrl: photo.imageUrl,
    imageSource: "https://example.org/wiki/File:fake.jpg" })).toBe("");
  expect(alternatePlaceImageUrl({ imageUrl: "https://example.org/fake.jpg",
    imageSource: photo.imageSource })).toBe("");
});

test("second verified photo batch has exact SQL identity and source/licence metadata", () => {
  const expected = ["우도","미케 비치","코끼리 자연 공원","침사추이 프롬나드","나카노시마 공원","요요기 공원","선유도공원","오륙도 스카이워크","청계천","쓰키지 장외시장","섭지코지","흰여울문화마을","센트럴 워터프런트 프롬나드","하이반 고개","오모이데 요코초","남포동 BIFF 광장","에식스 마켓","꼰 시장","핑크 성당","푸꾸옥 야시장","부평 깡통시장"];
  for (const name of expected) {
    const image = images.find(x => x.placeName === name);
    expect(image).toBeDefined();
    expect(image.placeId).toBeNull();
    expect(image.verifiedOn).toBe("2026-11-09");
    expect(image.imageUrl).toMatch(/^https:\/\/upload\.wikimedia\.org\/wikipedia\/commons\/thumb\//);
    expect(image.imageUrl).toContain("640px-");
    expect(image.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(image.author).toBeTruthy();
    expect(image.licenseUrl).toMatch(/^https:\/\//);
    const raw = { id: 99999, name: image.placeName, region: image.region, address: image.address, latitude: image.latitude, longitude: image.longitude };
    expect(resolvePlaceImage(raw)).toBe(image);
    expect(resolvePlaceImage({ ...raw, region: "전혀 다른 도시" })).toBeNull();
  }
});

test("curated third batch preserves matching for named locations without claiming backend IDs", () => {
  const expected = ["야나카 긴자", "아얄라 박물관", "오슬롭 고래상어 와칭", "타이쿤"];
  for (const name of expected) {
    const image = images.find(p => p.placeName === name);
    expect(image).toBeDefined();
    expect(image.placeId).toBeNull();
    expect(image.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(image.imageUrl).toMatch(/^https:\/\/upload\.wikimedia\.org\/wikipedia\/commons\/thumb\//);
    const place = {id:123456,name:image.placeName,region:image.region,
      address:image.address,latitude:image.latitude,longitude:image.longitude};
    expect(resolvePlaceImage(place)).toBe(image);
    expect(resolvePlaceImage({...place,region:"not this city"})).toBeNull();
  }
});
test("verified third-plus photo batch matches each destination and retains license proof", () => {
  const names = ["서울역사박물관","서울공예박물관","이화벽화마을","하늘공원","포린 수도원","옹핑 빌리지","하이 아일랜드 저수지 동쪽 댐"];
  for (const name of names) {
    const item = images.find(x => x.placeName === name);
    expect(item).toBeDefined();
    expect(item.placeId).toBeNull();
    expect(item.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(item.licenseUrl).toMatch(/^https:\/\//);
    const raw = {id:90000,name,region:item.region,address:item.address,
      latitude:item.latitude,longitude:item.longitude};
    expect(resolvePlaceImage(raw)).toBe(item);
    expect(resolvePlaceImage({...raw,name:"다른 장소"})).toBeNull();
  }
});
test("new Tokyo street and venue photos match only their exact SQL identities", () => {
  const names = ["하라주쿠 다케시타 거리","츠키시마 몬자 스트리트","료고쿠 국기관","미야시타 파크"];
  for (const name of names) {
    const photo=images.find(x=>x.placeName===name);
    expect(photo).toBeDefined();
    expect(photo.imageSource).toContain("commons.wikimedia.org/wiki/File:");
    expect(photo.licenseUrl).toMatch(/^https:\/\//);
    const place={name,region:photo.region,address:photo.address,latitude:photo.latitude,longitude:photo.longitude,id:9000};
    expect(resolvePlaceImage(place)).toBe(photo);
    expect(resolvePlaceImage({...place,address:"different address"})).toBeNull();
  }
});
test("review additions for Busan Sky Capsule and Huntington gardens match identity", () => {
  for (const name of ["해운대 블루라인파크", "헌팅턴 도서관·미술관·식물원"]) {
    const photo = images.find(x => x.placeName === name);
    expect(photo).toBeDefined();
    expect(photo.author).toBeTruthy();
    expect(photo.licenseUrl).toMatch(/^https:\/\//);
    const raw = {name,region:photo.region,address:photo.address,
      latitude:photo.latitude,longitude:photo.longitude,id:12500};
    expect(resolvePlaceImage(raw)).toBe(photo);
    expect(resolvePlaceImage({...raw,region:"not this city"})).toBeNull();
  }
});
test("named Jeju forest, tea museum and Camellia Hill photos remain location-specific", () => {
  for (const name of ["카멜리아 힐","제주 오설록 티뮤지엄","비자림"]) {
    const p=images.find(x=>x.placeName===name);
    expect(p).toBeDefined();
    expect(p.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(p.placeId).toBeNull();
    const raw={id:91111,name,region:p.region,address:p.address,
      latitude:p.latitude,longitude:p.longitude};
    expect(resolvePlaceImage(raw)).toBe(p);
    expect(resolvePlaceImage({...raw,latitude:0})).toBeNull();
  }
});

test("specific SeouI attractions use attributed on-location photos without asserting live IDs", () => {
  const names=["홍대거리","문화비축기지","서울함공원","망원시장","더현대 서울"];
  for (const name of names) {
    const img=images.find(x=>x.placeName===name);
    expect(img).toBeDefined();
    expect(img.placeId).toBeNull();
    expect(img.imageSource).toContain("commons.wikimedia.org/wiki/File:");
    expect(img.licenseUrl).toMatch(/^https:\/\//);
    const p={name,region:img.region,address:img.address,latitude:img.latitude,longitude:img.longitude,id:990000};
    expect(resolvePlaceImage(p)).toBe(img);
    expect(resolvePlaceImage({...p,region:"another"})).toBeNull();
  }
});

test("museum, named beach and Busan coastal trail map to exact SQL location only", () => {
  const names=["대한민국역사박물관","월정리 해변","이기대 수변공원"];
  for (const name of names) {
    const img=images.find(x=>x.placeName===name);
    expect(img).toBeDefined();
    expect(img.placeId).toBeNull();
    expect(img.author).toBeTruthy();
    expect(img.imageSource).toContain("commons.wikimedia.org/wiki/File:");
    const p={id:910000,name,region:img.region,address:img.address,latitude:img.latitude,longitude:img.longitude};
    expect(resolvePlaceImage(p)).toBe(img);
    expect(resolvePlaceImage({...p,name:"another"})).toBeNull();
  }
});

test("recent Tokyo architecture and shopping photos match verified exact place identities", () => {
  const names=["츠타야 서점 다이칸야마","진보초 고서점가","도쿄도미술관","선샤인시티"];
  for (const name of names) {
    const item=images.find(p=>p.placeName===name);
    expect(item).toBeDefined();
    expect(item.placeId).toBeNull();
    expect(item.licenseUrl).toMatch(/^https:\/\//);
    const p={id:91001,name,region:item.region,address:item.address,latitude:item.latitude,longitude:item.longitude};
    expect(resolvePlaceImage(p)).toBe(item);
    expect(resolvePlaceImage({...p,name:"wrong"})).toBeNull();
  }
});

test("Hong Kong site photos are identity-specific and use licensed source pages", () => {
  const names=["홍콩 역사박물관","홍콩 미술관","금붕어 시장","플라워 마켓","스탠리 메인 스트리트","빅웨이브베이"];
  for(const name of names) {
    const ph=images.find(x=>x.placeName===name);
    expect(ph).toBeDefined();
    expect(ph.placeId).toBeNull();
    expect(ph.author).toBeTruthy();
    expect(ph.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    const raw={id:91234,name,region:ph.region,address:ph.address,latitude:ph.latitude,longitude:ph.longitude};
    expect(resolvePlaceImage(raw)).toBe(ph);
    expect(resolvePlaceImage({...raw,region:"서울"})).toBeNull();
  }
});

test("Cebu landmark, market and mall photos preserve exact location, author and licence", () => {
  const names=["탑스 전망대","아얄라 센터 세부","SM 시사이드 시티","수그보 메르카도 (야시장)"];
  for(const name of names) {
    const photo=images.find(x=>x.placeName===name);
    expect(photo).toBeDefined();
    expect(photo.placeId).toBeNull();
    expect(photo.author).toBeTruthy();
    expect(photo.licenseUrl).toMatch(/^https:\/\//);
    const raw={id:910000,name,region:photo.region,address:photo.address,
      latitude:photo.latitude,longitude:photo.longitude};
    expect(resolvePlaceImage(raw)).toBe(photo);
    expect(resolvePlaceImage({...raw,latitude:0})).toBeNull();
  }
});

test("Hong Kong batch-03 photos preserve exact place identity and reuse proof", () => {
  const names=["웨스트 카오룽 아트 파크","제이드 마켓","캣 스트리트","IFC 몰","애버딘 프롬나드"];
  for(const name of names) {
    const photo=images.find(x=>x.placeName===name);
    expect(photo).toBeDefined();
    expect(photo.placeId).toBeNull();
    expect(photo.reviewBatch).toBe("2026-11-09-batch-03");
    expect(photo.author).toBeTruthy();
    expect(photo.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(photo.licenseUrl).toMatch(/^https:\/\//);
    const raw={id:920000,name,region:photo.region,address:photo.address,
      latitude:photo.latitude,longitude:photo.longitude};
    expect(resolvePlaceImage(raw)).toBe(photo);
    expect(resolvePlaceImage({...raw,region:"서울"})).toBeNull();
  }
});

test("official Seoul media photo host is narrowly allowlisted", () => {
  const approved="https://mediahub.seoul.go.kr/uploads/mediahub/2022/05/hiOyAnFauPSVjChDvANdlFiBNbMDeNRR.jpg";
  expect(placeImageUrl({imageUrl:approved})).toBe(approved);
  expect(placeImageUrl({imageUrl:"https://mediahub.seoul.go.kr/other/photo.jpg"})).toBe("");
  expect(placeImageUrl({imageUrl:"https://example.com/photo.jpg"})).toBe("");
});

test("batch-04 replacements and twenty new mappings keep exact place identity", () => {
  const names=["망원시장","수그보 메르카도 (야시장)","제이드 마켓","캣 스트리트","IFC 몰","도쿄 디즈니씨","도쿄 캐릭터 스트리트","오쿠타마호","스미다 수족관","팀랩 보더리스","마루노우치 나카도리","스타 시티","더 패닌슐라 마닐라","성수동 카페거리","서소문성지역사박물관","서울약령시한의약박물관","서울식물원","더베이101","아홉산숲","방끄라차오 시 나콘 쿠언 칸 공원","아이콘시암","마하나콘 스카이워크","도쿄 라멘 스트리트","스모 박물관","마닐라 오션 파크","타임스퀘어 영등포","롯데월드몰","라마 섬"];
  expect(names).toHaveLength(28);
  for(const name of names) {
    const photo=images.find(x=>x.placeName===name);
    expect(photo).toBeDefined();
    expect(photo.reviewBatch).toBe("2026-11-09-batch-04");
    expect(photo.author).toBeTruthy();
    expect(photo.licenseUrl).toMatch(/^https:\/\//);
    const raw={id:930000,name,region:photo.region,address:photo.address,latitude:photo.latitude,longitude:photo.longitude};
    expect(resolvePlaceImage(raw)).toBe(photo);
    expect(resolvePlaceImage({...raw,latitude:0})).toBeNull();
  }
});

test("canonical Commons file redirects are narrowly allowlisted", () => {
  const ok="https://commons.wikimedia.org/wiki/Special:Redirect/file/Seochon%20scene.jpg?width=960";
  expect(placeImageUrl({imageUrl:ok})).toBe(ok);
  expect(placeImageUrl({imageUrl:"https://commons.wikimedia.org/wiki/Special:Redirect/file/%2Fetc%2Fpasswd?width=960"})).toBe("");
  expect(placeImageUrl({imageUrl:"https://commons.wikimedia.org/wiki/Special:Redirect/file/Seochon%20scene.jpg?width=1200"})).toBe("");
  expect(placeImageUrl({imageUrl:"https://evil.example/wiki/Special:Redirect/file/a.jpg?width=960"})).toBe("");
});

test("batch-05 adds forty canonical Commons mappings with exact SQL identity", () => {
  const names=["도쿄 토요스 만요클럽","스몰 월즈","워너 브라더스 스튜디오 투어 도쿄","콘래드 마닐라","페어몬트 마카티","서촌마을","이태원 경리단길","신사동 가로수길","삼청동","여의도한강공원","아차산","대학로","한양도성 백악구간","국립극장","주상절리 파도소리길","사려니숲길","한라산 (영실코스)","성이시돌목장","곽지해수욕장 (과물노천탕)","웨스틴 조선 부산","그랜드 조선 부산","롯데호텔 제주","방콕 현대미술관 모카","비스타 허모사 자연공원","워너브라더스 스튜디오 투어","로즈우드 홍콩","홍콩 오션파크 메리어트 호텔","어퍼 하우스 (The Upper House)","클리어워터베이 세컨드 비치","워터 월드 오션파크","후아이 퉁 타오 호수","매림 식물원","원 님만","빈펄 사파리","호국사","지중해 마을","영응사","손짜 반도 드라이브","오행산 동굴 탐험","바나힐 프렌치 빌리지"];
  expect(names).toHaveLength(40);
  for(const name of names) {
    const photo=images.find(x=>x.placeName===name);
    expect(photo).toBeDefined();
    expect(photo.reviewBatch).toBe("2026-11-09-batch-05");
    expect(photo.placeId).toBeNull();
    expect(photo.author).toBeTruthy();
    expect(photo.imageUrl).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/Special:Redirect\/file\//);
    expect(photo.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(photo.licenseUrl).toMatch(/^https?:\/\//);
    const raw={id:940000,name,region:photo.region,address:photo.address,latitude:photo.latitude,longitude:photo.longitude};
    expect(resolvePlaceImage(raw)).toBe(photo);
    expect(resolvePlaceImage({...raw,region:"잘못된지역"})).toBeNull();
  }
});

test("batch-06 includes one Seochon replacement and forty new exact mappings", () => {
  const names=["서촌마을","한강공원 (반포/뚝섬)","아모레퍼시픽미술관","백인제가옥","청담패션거리","부암동","북악스카이웨이 팔각정","포시즌스 호텔 서울","돈의문박물관마을","압구정 로데오거리","잠실한강공원","감포항 & 송대말등대","전포카페거리","시라오 가든","세부 사파리 & 어드벤처 파크","올랑고섬 패키지","판단논섬","10,000 장미 카페","제이파크 아일랜드 리조트","샹그릴라 막탄 리조트","쉐라톤 세부 막탄 리조트","더 마르코 폴로 플라자","포시즌스 호텔 방콕 앳 차오프라야 리버","아난타라 리버사이드 방콕 리조트","짜오프라야 관광 보트","셔터스 온 더 비치","테라니아 리조트","어반 라이트","원 호텔 브루클린 브리지","더 윌리엄 베일","얏록 (Yat Lok)","타마린드 빌리지","함닌 어촌 마을","빈원더스","JW 메리어트 푸꾸옥","코코넛 배 탑승","하얏트 리젠시 다낭","사랑의 부두","경주엑스포대공원","시그니엘 부산","파크 하얏트 서울"];
  expect(names).toHaveLength(41);
  expect(names.filter(name=>name==="서촌마을")).toHaveLength(1);
  for(const name of names) {
    const photo=images.find(x=>x.placeName===name);
    expect(photo).toBeDefined();
    expect(photo.reviewBatch).toBe("2026-11-09-batch-06");
    expect(photo.author).toBeTruthy();
    expect(photo.imageUrl).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/Special:Redirect\/file\//);
    expect(photo.imageSource).toMatch(/^https:\/\/commons\.wikimedia\.org\/wiki\/File:/);
    expect(photo.licenseUrl).toMatch(/^https?:\/\//);
    const raw={id:950000,name,region:photo.region,address:photo.address,latitude:photo.latitude,longitude:photo.longitude};
    expect(resolvePlaceImage(raw)).toBe(photo);
    expect(resolvePlaceImage({...raw,latitude:0})).toBeNull();
  }
  const seochon=images.find(x=>x.placeName==="서촌마을");
  expect(seochon.imageTitle).toBe("Seochon Village, Nuha-dong.jpg");
  expect(seochon.credit).toBe("verified-629");
});

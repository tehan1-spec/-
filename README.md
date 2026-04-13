# Pokedex API

Spring Boot 3.2 + Java 17 기반 포켓몬 도감 API 문서입니다.

- Base URL: `http://localhost:8080`
- Content-Type: `application/json`
- 주요 리소스: `Pokemon`

---

## API 엔드포인트 목록

### Pokemon CRUD

- `GET /api/pokemons` : 포켓몬 전체 조회 (페이징)
- `GET /api/pokemons/{number}` : 도감번호로 단건 조회
- `POST /api/pokemons` : 포켓몬 생성
- `PUT /api/pokemons/{number}` : 포켓몬 수정
- `DELETE /api/pokemons/{number}` : 포켓몬 삭제

### Pokemon 검색

- `GET /api/pokemons/search?name={name}&type={type}&page=0&size=20&sort=number,asc`
  - `name`, `type` 중 하나 이상 필수
  - `sort`에 스탯 필드 사용 가능: `hp`, `attack`, `defense`, `specialAttack`, `specialDefense`, `speed`

### 진화 정보 포함 조회 (N+1 비교용)

- `GET /api/pokemons/with-evolution/fetch-join`
- `GET /api/pokemons/with-evolution/entity-graph`
- `GET /api/pokemons/with-evolution/dto-projection`

---

## 데이터 모델

### PokemonDto

```json
{
  "id": 25,
  "number": 25,
  "name": "피카츄",
  "englishName": "Pikachu",
  "type1": "ELECTRIC",
  "type2": null,
  "hp": 35,
  "attack": 55,
  "defense": 40,
  "specialAttack": 50,
  "specialDefense": 50,
  "speed": 90,
  "generation": 1,
  "description": "전기를 저장하는 볼주머니를 가진 포켓몬",
  "imageUrl": "https://example.com/pokemon/25.png"
}
```

### PokemonEvolutionDto

```json
{
  "id": 25,
  "number": 25,
  "name": "피카츄",
  "nextEvolutionPokemonIds": [26]
}
```

---

## 요청/응답 예시

### 1) 전체 포켓몬 조회 (페이징)

`GET /api/pokemons?page=0&size=2&sort=number,asc`

응답 `200 OK`

```json
{
  "content": [
    {
      "id": 1,
      "number": 1,
      "name": "이상해씨",
      "englishName": "Bulbasaur",
      "type1": "GRASS",
      "type2": "POISON",
      "hp": 45,
      "attack": 49,
      "defense": 49,
      "specialAttack": 65,
      "specialDefense": 65,
      "speed": 45,
      "generation": 1,
      "description": "등의 씨앗이 자란다",
      "imageUrl": "https://example.com/pokemon/1.png"
    },
    {
      "id": 4,
      "number": 4,
      "name": "파이리",
      "englishName": "Charmander",
      "type1": "FIRE",
      "type2": null,
      "hp": 39,
      "attack": 52,
      "defense": 43,
      "specialAttack": 60,
      "specialDefense": 50,
      "speed": 65,
      "generation": 1,
      "description": "꼬리의 불꽃이 생명력",
      "imageUrl": "https://example.com/pokemon/4.png"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 2
  },
  "totalElements": 151,
  "totalPages": 76,
  "last": false,
  "first": true,
  "number": 0,
  "size": 2
}
```

### 2) 도감번호 단건 조회

`GET /api/pokemons/25`

응답 `200 OK`

```json
{
  "id": 25,
  "number": 25,
  "name": "피카츄",
  "englishName": "Pikachu",
  "type1": "ELECTRIC",
  "type2": null,
  "hp": 35,
  "attack": 55,
  "defense": 40,
  "specialAttack": 50,
  "specialDefense": 50,
  "speed": 90,
  "generation": 1,
  "description": "전기를 저장하는 볼주머니를 가진 포켓몬",
  "imageUrl": "https://example.com/pokemon/25.png"
}
```

### 3) 포켓몬 생성

`POST /api/pokemons`

요청

```json
{
  "number": 133,
  "name": "이브이",
  "englishName": "Eevee",
  "type1": "NORMAL",
  "type2": null,
  "hp": 55,
  "attack": 55,
  "defense": 50,
  "specialAttack": 45,
  "specialDefense": 65,
  "speed": 55,
  "generation": 1,
  "description": "진화 가능성이 높은 포켓몬",
  "imageUrl": "https://example.com/pokemon/133.png"
}
```

응답 `201 Created`

```json
{
  "id": 133,
  "number": 133,
  "name": "이브이",
  "englishName": "Eevee",
  "type1": "NORMAL",
  "type2": null,
  "hp": 55,
  "attack": 55,
  "defense": 50,
  "specialAttack": 45,
  "specialDefense": 65,
  "speed": 55,
  "generation": 1,
  "description": "진화 가능성이 높은 포켓몬",
  "imageUrl": "https://example.com/pokemon/133.png"
}
```

### 4) 포켓몬 수정

`PUT /api/pokemons/133`

요청

```json
{
  "number": 133,
  "name": "이브이",
  "englishName": "Eevee",
  "type1": "NORMAL",
  "type2": null,
  "hp": 60,
  "attack": 55,
  "defense": 50,
  "specialAttack": 45,
  "specialDefense": 65,
  "speed": 55,
  "generation": 1,
  "description": "업데이트된 설명",
  "imageUrl": "https://example.com/pokemon/133.png"
}
```

응답 `200 OK`

```json
{
  "id": 133,
  "number": 133,
  "name": "이브이",
  "englishName": "Eevee",
  "type1": "NORMAL",
  "type2": null,
  "hp": 60,
  "attack": 55,
  "defense": 50,
  "specialAttack": 45,
  "specialDefense": 65,
  "speed": 55,
  "generation": 1,
  "description": "업데이트된 설명",
  "imageUrl": "https://example.com/pokemon/133.png"
}
```

### 5) 포켓몬 삭제

`DELETE /api/pokemons/133`

응답 `204 No Content`

### 6) 이름/타입 검색 (페이징 포함)

`GET /api/pokemons/search?name=피카&type=ELECTRIC&page=0&size=10&sort=speed,desc`

응답 `200 OK` (Page 형태)

### 7) 진화 정보 포함 조회

- `GET /api/pokemons/with-evolution/fetch-join`
- `GET /api/pokemons/with-evolution/entity-graph`
- `GET /api/pokemons/with-evolution/dto-projection`

응답 `200 OK`

```json
[
  {
    "id": 25,
    "number": 25,
    "name": "피카츄",
    "nextEvolutionPokemonIds": [26]
  }
]
```

---

## 에러 코드

| HTTP 상태 | 코드 | 설명 |
|---|---|---|
| 400 | `BAD_REQUEST` | 검색 API에서 `name`, `type` 둘 다 없는 경우 |
| 404 | `POKEMON_NOT_FOUND` | 요청한 포켓몬이 없는 경우 |
| 500 | `INTERNAL_SERVER_ERROR` | 서버 내부 오류 |

### 404 에러 응답 예시

```json
{
  "message": "Pokemon not found with number: 9999"
}
```

---

## curl 예제

### 전체 조회

```bash
curl -X GET "http://localhost:8080/api/pokemons?page=0&size=20&sort=number,asc"
```

### 단건 조회

```bash
curl -X GET "http://localhost:8080/api/pokemons/25"
```

### 생성

```bash
curl -X POST "http://localhost:8080/api/pokemons" \
  -H "Content-Type: application/json" \
  -d '{
    "number": 133,
    "name": "이브이",
    "englishName": "Eevee",
    "type1": "NORMAL",
    "type2": null,
    "hp": 55,
    "attack": 55,
    "defense": 50,
    "specialAttack": 45,
    "specialDefense": 65,
    "speed": 55,
    "generation": 1,
    "description": "진화 가능성이 높은 포켓몬",
    "imageUrl": "https://example.com/pokemon/133.png"
  }'
```

### 수정

```bash
curl -X PUT "http://localhost:8080/api/pokemons/133" \
  -H "Content-Type: application/json" \
  -d '{
    "number": 133,
    "name": "이브이",
    "englishName": "Eevee",
    "type1": "NORMAL",
    "type2": null,
    "hp": 60,
    "attack": 55,
    "defense": 50,
    "specialAttack": 45,
    "specialDefense": 65,
    "speed": 55,
    "generation": 1,
    "description": "업데이트된 설명",
    "imageUrl": "https://example.com/pokemon/133.png"
  }'
```

### 삭제

```bash
curl -X DELETE "http://localhost:8080/api/pokemons/133"
```

### 검색 (이름 + 타입 + 페이징 + 정렬)

```bash
curl -X GET "http://localhost:8080/api/pokemons/search?name=피카&type=ELECTRIC&page=0&size=10&sort=speed,desc"
```

### 진화 정보 포함 조회 (3가지 방식)

```bash
curl -X GET "http://localhost:8080/api/pokemons/with-evolution/fetch-join"
curl -X GET "http://localhost:8080/api/pokemons/with-evolution/entity-graph"
curl -X GET "http://localhost:8080/api/pokemons/with-evolution/dto-projection"
```
# 3
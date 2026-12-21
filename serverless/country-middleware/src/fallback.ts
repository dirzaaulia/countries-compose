const FALLBACK_DATASET_URL =
  "https://raw.githubusercontent.com/mledoze/countries/master/countries.json";
const DATASET_TTL_MS = 6 * 60 * 60 * 1000;

interface MledozeCountry {
  name?: {
    common?: string;
    official?: string;
    native?: Record<string, { common?: string; official?: string }>;
  };
  altSpellings?: string[];
  tld?: string[];
  cca2?: string;
  cca3?: string;
  ccn3?: string;
  cioc?: string;
  independent?: boolean;
  unMember?: boolean;
  currencies?: Record<string, { name?: string; symbol?: string }>;
  idd?: { root?: string; suffixes?: string[] };
  capital?: string[];
  region?: string;
  subregion?: string;
  languages?: Record<string, string>;
  latlng?: number[];
  landlocked?: boolean;
  borders?: string[];
  area?: number;
  flag?: string;
  demonyms?: Record<string, { m?: string; f?: string }>;
}

let cachedMap: Map<string, MledozeCountry> | null = null;
let cachedAt = 0;

function mapMledozeToRestCountryV5(entry: MledozeCountry) {
  const commonName = entry.name?.common ?? "";
  const root = entry.idd?.root ?? "";
  const suffixes = entry.idd?.suffixes ?? [];
  const callingCodes = root
    ? suffixes.length > 0
      ? suffixes.map((s) => `${root}${s}`.replace(/^\+/, ""))
      : [root.replace(/^\+/, "")]
    : [];

  const currencies = Object.entries(entry.currencies ?? {}).map(([code, v]) => ({
    code,
    name: v?.name ?? code,
    symbol: v?.symbol ?? null,
  }));

  const languages = Object.entries(entry.languages ?? {}).map(([iso639_3, name]) => ({
    iso639_3,
    name,
  }));

  const lat = entry.latlng && entry.latlng.length >= 2 ? entry.latlng[0] : null;
  const lng = entry.latlng && entry.latlng.length >= 2 ? entry.latlng[1] : null;

  return {
    names: {
      common: entry.name?.common ?? null,
      official: entry.name?.official ?? null,
      alternates: entry.altSpellings ?? [],
      native: entry.name?.native ?? {},
    },
    codes: {
      alpha_2: entry.cca2 ?? null,
      alpha_3: entry.cca3 ?? null,
      ccn3: entry.ccn3 ?? null,
      cioc: entry.cioc ?? null,
    },
    flag: {
      emoji: entry.flag ?? null,
    },
    capitals: (entry.capital ?? []).map((name, idx) => ({
      name,
      attributes: { primary: idx === 0 },
    })),
    region: entry.region ?? null,
    subregion: entry.subregion ?? null,
    area:
      entry.area != null
        ? {
            kilometers: entry.area,
            miles: entry.area * 0.386102,
          }
        : null,
    borders: entry.borders ?? [],
    calling_codes: callingCodes,
    currencies,
    languages,
    tlds: entry.tld ?? [],
    landlocked: entry.landlocked ?? null,
    demonyms: entry.demonyms?.eng ? { eng: entry.demonyms.eng } : undefined,
    classification: {
      sovereign: entry.independent ?? null,
      un_member: entry.unMember ?? null,
    },
    memberships: {
      un: entry.unMember ?? null,
    },
    coordinates: lat != null && lng != null ? { lat, lng } : null,
    links: {
      wikipedia: commonName
        ? `https://en.wikipedia.org/wiki/${encodeURIComponent(commonName.replace(/ /g, "_"))}`
        : null,
      google_maps:
        lat != null && lng != null
          ? `https://www.google.com/maps/search/?api=1&query=${lat},${lng}`
          : null,
    },
  };
}

export async function fetchFallbackCountry(
  code: string,
  fetcher: typeof fetch = fetch
): Promise<any | null> {
  const now = Date.now();
  if (!cachedMap || now - cachedAt > DATASET_TTL_MS) {
    const res = await fetcher(FALLBACK_DATASET_URL, {
      signal: AbortSignal.timeout(10000),
    });
    if (!res.ok) return null;
    const rawList = (await res.json()) as MledozeCountry[];
    const nextMap = new Map<string, MledozeCountry>();
    for (const item of rawList) {
      if (item.cca2) nextMap.set(item.cca2.toUpperCase(), item);
      if (item.cca3) nextMap.set(item.cca3.toUpperCase(), item);
    }
    cachedMap = nextMap;
    cachedAt = now;
  }

  const found = cachedMap.get(code.toUpperCase());
  return found ? mapMledozeToRestCountryV5(found) : null;
}

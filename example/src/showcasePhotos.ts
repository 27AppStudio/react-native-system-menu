// Photos from Unsplash (unsplash.com, Unsplash License), hotlinked as its API guidelines ask.
// Credited in the README under the screenshots. Picked with the Unsplash API search.
export type Photo = { id: string; url: string; by: string; page: string };

export const sized = (p: Photo, w: number, h = w) =>
  `${p.url}&w=${w}&h=${h}&fit=crop&q=80&auto=format`;

export const LISBON: Photo = {
  id: 'bmCIfdTASLE',
  url: 'https://images.unsplash.com/photo-1550759876-3971cbd6f42d?ixid=M3wxMTM4ODM5fDB8MXxzZWFyY2h8Mnx8bGlzYm9uJTIwdHJhbXxlbnwwfDJ8fHwxNzk2NzE5MDcxfDA&ixlib=rb-4.1.0',
  by: 'Martin Kallur',
  page: 'https://unsplash.com/photos/yellow-tram-on-road-during-daytime-bmCIfdTASLE',
};

export const ALPS: Photo = {
  id: 'D-Kwm0VQ1RM',
  url: 'https://images.unsplash.com/photo-1700643871727-fdadf5290535?ixid=M3wxMTM4ODM5fDB8MXxzZWFyY2h8NHx8YWxwcyUyMGhpa2luZ3xlbnwwfDJ8fHwxNzk2NzE5MDcyfDA&ixlib=rb-4.1.0',
  by: 'Christopher Politano',
  page: 'https://unsplash.com/photos/a-mountain-range-with-a-lake-in-the-foreground-and-snow-capped-mountains-in-the-D-Kwm0VQ1RM',
};

export const AMALFI: Photo = {
  id: 'JLYw4IkR6-Y',
  url: 'https://images.unsplash.com/photo-1765572444409-446c0b1d7792?ixid=M3wxMTM4ODM5fDB8MXxzZWFyY2h8NHx8YW1hbGZpJTIwY29hc3R8ZW58MHwyfHx8MTc5NjcxOTA3M3ww&ixlib=rb-4.1.0',
  by: 'Elijah Cobb',
  page: 'https://unsplash.com/photos/coastal-town-nestled-along-a-steep-mountainside-overlooking-the-sea-JLYw4IkR6-Y',
};

export const ICELAND: Photo = {
  id: 'GFSYoVzdzAo',
  url: 'https://images.unsplash.com/photo-1591859446461-9decaeed1f03?ixid=M3wxMTM4ODM5fDB8MXxzZWFyY2h8M3x8aWNlbGFuZCUyMHdhdGVyZmFsbHxlbnwwfDJ8fHwxNzk2NzE5MDczfDA&ixlib=rb-4.1.0',
  by: 'Hari Nandakumar',
  page: 'https://unsplash.com/photos/green-and-white-mountain-under-blue-sky-during-daytime-GFSYoVzdzAo',
};

export const KYOTO: Photo = {
  id: 'ckTdLBDn-s8',
  url: 'https://images.unsplash.com/photo-1582752438560-621fcca4da3a?ixid=M3wxMTM4ODM5fDB8MXxzZWFyY2h8MXx8a3lvdG8lMjB0ZW1wbGV8ZW58MHwyfHx8MTc5NjcxOTA3Mnww&ixlib=rb-4.1.0',
  by: 'Yusheng Deng',
  page: 'https://unsplash.com/photos/brown-and-white-temple-under-blue-sky-during-daytime-ckTdLBDn-s8',
};

export const PARIS: Photo = {
  id: 'HnrUR8pUpWI',
  url: 'https://images.unsplash.com/photo-1775210563411-acb451a6b774?ixid=M3wxMTM4ODM5fDB8MXxzZWFyY2h8M3x8cGFyaXMlMjBjYWZlfGVufDB8Mnx8fDE3OTY3MTkwNzN8MA&ixlib=rb-4.1.0',
  by: 'T',
  page: 'https://unsplash.com/photos/outdoor-cafe-tables-and-chairs-on-a-sidewalk-HnrUR8pUpWI',
};

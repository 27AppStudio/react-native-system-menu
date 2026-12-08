import {
  Image,
  Platform,
  StatusBar,
  StyleSheet,
  Text,
  useColorScheme,
  View,
} from 'react-native';
import { ContextMenu } from '@27appstudio/react-native-system-menu';
import type { ContextMenuAction } from '@27appstudio/react-native-system-menu';

import {
  ALPS,
  AMALFI,
  ICELAND,
  KYOTO,
  LISBON,
  PARIS,
  sized,
  type Photo,
} from './showcasePhotos';

// The README screenshots: a photo app's albums, with the menu of the first album open.
// capture.sh long-presses the Lisbon card (testID showcase-lisbon). The tint (Splitify's
// default: ink, and cream in dark mode) colors the header button.
const TINT = { light: '#050F27', dark: '#FAF0D8' };
const DESTRUCTIVE = { light: '#FF3B30', dark: '#FF453A' };

const PALETTE = {
  light: {
    background: '#F2F2F7',
    card: '#FFFFFF',
    label: '#111114',
    onTint: '#FFFFFF',
    secondary: '#6E6E73',
  },
  dark: {
    background: '#000000',
    card: '#1C1C1E',
    label: '#F5F5F7',
    onTint: '#050F27',
    secondary: '#98989F',
  },
};

const ALBUMS: { id: string; title: string; count: number; photo: Photo }[] = [
  { id: 'lisbon', title: 'Lisbon', count: 248, photo: LISBON },
  { id: 'alps', title: 'Bernese Alps', count: 132, photo: ALPS },
  { id: 'amalfi', title: 'Amalfi Coast', count: 96, photo: AMALFI },
  { id: 'iceland', title: 'Iceland', count: 311, photo: ICELAND },
  { id: 'kyoto', title: 'Kyoto', count: 174, photo: KYOTO },
  { id: 'paris', title: 'Paris', count: 58, photo: PARIS },
];

const ACTIONS: ContextMenuAction[] = [
  {
    id: 'share',
    title: 'Share',
    systemImage: 'square.and.arrow.up',
    androidIcon: 'ic_share',
  },
  {
    id: 'favorite',
    title: 'Add to Favorites',
    systemImage: 'heart',
    androidIcon: 'ic_favorite',
  },
  {
    id: 'rename',
    title: 'Rename',
    systemImage: 'pencil',
    androidIcon: 'ic_edit',
  },
  {
    id: 'delete',
    title: 'Delete Album',
    systemImage: 'trash',
    androidIcon: 'ic_delete',
    destructive: true,
  },
];

export function Showcase() {
  const scheme = useColorScheme() === 'dark' ? 'dark' : 'light';
  const c = PALETTE[scheme];
  const tint = TINT[scheme];

  // Below the status bar: iOS's height on these iPhones, Android's own.
  const headerTop = {
    paddingTop:
      Platform.OS === 'ios' ? 62 : 12 + (StatusBar.currentHeight ?? 0),
  };

  return (
    <View style={[styles.screen, { backgroundColor: c.background }]}>
      <StatusBar
        barStyle={scheme === 'dark' ? 'light-content' : 'dark-content'}
      />
      <View style={[styles.header, headerTop]}>
        <View>
          <Text style={[styles.title, { color: c.label }]}>Albums</Text>
          <Text style={[styles.subtitle, { color: c.secondary }]}>
            6 trips · 1,019 photos
          </Text>
        </View>
        <View style={[styles.add, { backgroundColor: tint }]}>
          <Text style={[styles.addText, { color: c.onTint }]}>+</Text>
        </View>
      </View>
      <View style={styles.grid}>
        {ALBUMS.map((album) => (
          <ContextMenu
            actions={ACTIONS}
            androidDestructiveColor={DESTRUCTIVE[scheme]}
            iosPreviewCornerRadius={22}
            key={album.id}
            style={styles.cell}
            testID={`showcase-${album.id}`}
          >
            <View style={[styles.card, { backgroundColor: c.card }]}>
              <Image
                source={{ uri: sized(album.photo, 600) }}
                style={styles.cover}
              />
              <Text style={[styles.name, { color: c.label }]}>
                {album.title}
              </Text>
              <Text style={[styles.count, { color: c.secondary }]}>
                {album.count} photos
              </Text>
            </View>
          </ContextMenu>
        ))}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  add: {
    alignItems: 'center',
    borderRadius: 18,
    height: 36,
    justifyContent: 'center',
    width: 36,
  },
  addText: { fontSize: 24, fontWeight: '400', lineHeight: 28 },
  card: { borderRadius: 22, padding: 8, paddingBottom: 12 },
  cell: { width: '47.8%' },
  count: { fontSize: 13, marginLeft: 4, marginTop: 2 },
  cover: { aspectRatio: 1, borderRadius: 15, width: '100%' },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    rowGap: 14,
  },
  header: {
    alignItems: 'center',
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingBottom: 16,
    paddingHorizontal: 20,
  },
  name: { fontSize: 16, fontWeight: '600', marginLeft: 4, marginTop: 10 },
  screen: { flex: 1 },
  subtitle: { fontSize: 14, marginTop: 2 },
  title: { fontSize: 34, fontWeight: '700' },
});

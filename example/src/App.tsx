import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';

import { Bench } from './Bench';
import { Showcase } from './Showcase';
import { StackScreen } from './StackScreen';

const Stack = createNativeStackNavigator();

export default function App() {
  return (
    <NavigationContainer>
      <Stack.Navigator>
        <Stack.Screen name="Bench" options={{ headerShown: false }}>
          {({ navigation }) => (
            <Bench
              onOpenShowcase={() => navigation.navigate('Showcase')}
              onOpenStack={() => navigation.navigate('Animated')}
            />
          )}
        </Stack.Screen>
        <Stack.Screen component={StackScreen} name="Animated" />
        <Stack.Screen
          component={Showcase}
          name="Showcase"
          options={{ headerShown: false }}
        />
      </Stack.Navigator>
    </NavigationContainer>
  );
}
